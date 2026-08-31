package com.astrafit.app.band

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.astrafit.app.AstraFitApplication
import com.yc.nadalsdk.bean.ActivityRemind
import com.yc.nadalsdk.bean.Alarm
import com.yc.nadalsdk.bean.BatteryInfo
import com.yc.nadalsdk.bean.DeviceInfo
import com.yc.nadalsdk.bean.DeviceInfoRequest
import com.yc.nadalsdk.bean.DrinkWaterRemindInfo
import com.yc.nadalsdk.bean.FitnessData
import com.yc.nadalsdk.bean.FitnessHeartRateData
import com.yc.nadalsdk.bean.FitnessOxygenData
import com.yc.nadalsdk.bean.FitnessStepData
import com.yc.nadalsdk.bean.HeartRateIntervalConfig
import com.yc.nadalsdk.bean.MotionGoalConfig
import com.yc.nadalsdk.bean.SleepData
import com.yc.nadalsdk.bean.StressData
import com.yc.nadalsdk.bean.TimeClock
import com.yc.nadalsdk.bean.UserPhysicalInfo
import com.yc.nadalsdk.bean.WorkoutData
import com.yc.nadalsdk.ble.open.UteBleClient
import com.yc.nadalsdk.ble.open.UteBleConnection
import com.yc.nadalsdk.listener.BleConnectStateListener
import com.yc.nadalsdk.scan.UteScanCallback
import com.yc.nadalsdk.scan.UteScanDevice
import io.flutter.plugin.common.BinaryMessenger
import io.flutter.plugin.common.EventChannel
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.Executors

/**
 * Platform bridge to the UTE watch SDK.
 *
 * Deliberately a thin transport: it calls the SDK, normalises the beans into
 * plain maps, and hands them to Dart. All aggregation and domain logic lives in
 * Dart (`UtePayloadParser`) so it is not duplicated per platform.
 *
 * Every SDK command is a *blocking* call, so nothing here may run on the main
 * thread — work is dispatched to a single-threaded executor (the SDK is not
 * safe to call concurrently) and results are posted back on the main looper,
 * which is the only thread a MethodChannel Result may be completed on.
 */
class UteBandBridge(private val context: Context) {

    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    private var methodChannel: MethodChannel? = null
    private var stateChannel: EventChannel? = null
    private var scanChannel: EventChannel? = null

    private var stateSink: EventChannel.EventSink? = null
    private var scanSink: EventChannel.EventSink? = null

    private val client: UteBleClient?
        get() = AstraFitApplication.client ?: UteBleClient.getUteBleClient()

    private val connection: UteBleConnection?
        get() = client?.uteBleConnection

    private val connectStateListener = BleConnectStateListener { status ->
        val label = when (status) {
            BleConnectStateListener.STATE_CONNECTED -> "connected"
            BleConnectStateListener.STATE_CONNECTING -> "connecting"
            BleConnectStateListener.STATE_DISCONNECTED -> "disconnected"
            else -> null
        }
        if (label != null) {
            main.post { stateSink?.success(mapOf("state" to label)) }
        }
    }

    fun attach(messenger: BinaryMessenger) {
        methodChannel = MethodChannel(messenger, CHANNEL).also {
            it.setMethodCallHandler(::onMethodCall)
        }
        stateChannel = EventChannel(messenger, STATE_CHANNEL).also {
            it.setStreamHandler(object : EventChannel.StreamHandler {
                override fun onListen(arguments: Any?, events: EventChannel.EventSink?) {
                    stateSink = events
                    // Registering the listener reaches into the SDK, which
                    // lazily builds its GATT connection object and can block.
                    // onListen runs on the platform main thread, so doing that
                    // here freezes the whole UI.
                    worker.execute {
                        val connected = runCatching {
                            connection?.setConnectStateListener(connectStateListener)
                            client?.isConnected == true
                        }.getOrDefault(false)
                        // Replay current state so a late listener is not stranded.
                        main.post {
                            stateSink?.success(
                                mapOf(
                                    "state" to
                                        if (connected) "connected" else "disconnected"
                                )
                            )
                        }
                    }
                }

                override fun onCancel(arguments: Any?) {
                    stateSink = null
                }
            })
        }
        scanChannel = EventChannel(messenger, SCAN_CHANNEL).also {
            it.setStreamHandler(object : EventChannel.StreamHandler {
                override fun onListen(arguments: Any?, events: EventChannel.EventSink?) {
                    scanSink = events
                }

                override fun onCancel(arguments: Any?) {
                    scanSink = null
                }
            })
        }
    }

    fun detach() {
        methodChannel?.setMethodCallHandler(null)
        stateChannel?.setStreamHandler(null)
        scanChannel?.setStreamHandler(null)
        methodChannel = null
        stateChannel = null
        scanChannel = null
        stateSink = null
        scanSink = null
        worker.shutdown()
    }

    /**
     * Nothing here may touch the SDK directly.
     *
     * MethodChannel handlers run on the platform main thread, and every UTE
     * call — including the ones that look like cheap getters — can block on
     * GATT I/O. A blocked main thread is an ANR: the last frame stays on
     * screen and the app stops responding to touch. So every branch hands off
     * to [dispatch], which runs on the worker and posts the result back.
     */
    private fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        dispatch(call, result)
    }

    /** Runs on the worker. Throws [BandError] to surface a typed failure. */
    @SuppressLint("MissingPermission")
    private fun startScan(call: MethodCall): Any? {
        val timeout = (call.argument<Int>("timeoutMs") ?: 12_000).toLong()
        val bleClient = client
            ?: throw BandError("unavailable", "Bluetooth is not available on this device.")
        if (!bleClient.isBluetoothEnable) {
            throw BandError("bluetooth_off", "Bluetooth is turned off.")
        }

        val started = bleClient.scanDevice(object : UteScanCallback {
            override fun onScanning(device: UteScanDevice) {
                emitDevice(device)
            }

            override fun onScanComplete(scanDeviceList: MutableList<UteScanDevice>?) {
                scanDeviceList?.forEach { emitDevice(it) }
            }

            override fun onScanFailed(errorCode: Int) {
                main.post { scanSink?.error("scan_failed", "Scan failed ($errorCode)", null) }
            }
        }, timeout)

        if (!started) throw BandError("scan_failed", "Could not start scanning.")
        return null
    }

    @SuppressLint("MissingPermission")
    private fun emitDevice(device: UteScanDevice) {
        val bt = device.device ?: return
        val address = bt.address ?: return
        // Bands with no advertised name are almost always unrelated
        // peripherals; a screenless band the user is binding always has one.
        val name = runCatching { bt.name }.getOrNull() ?: return
        if (name.isBlank()) return
        main.post {
            scanSink?.success(
                mapOf(
                    "name" to name,
                    "address" to address,
                    "rssi" to device.rssi
                )
            )
        }
    }

    /** Runs on the worker. */
    @SuppressLint("MissingPermission")
    private fun connect(call: MethodCall): Boolean {
        val address = call.argument<String>("address")
        if (address.isNullOrBlank()) {
            throw BandError("bad_args", "A band address is required.")
        }
        val bleClient = client
            ?: throw BandError("unavailable", "Bluetooth is not available on this device.")

        runCatching { bleClient.cancelScan() }

        if (bleClient.isConnected(address)) return true

        main.post { stateSink?.success(mapOf("state" to "connecting")) }
        val conn = bleClient.connect(address)
        conn?.setConnectStateListener(connectStateListener)
        // `connect` is asynchronous; the connected state arrives through the
        // listener. Report the attempt as started rather than blocking here.
        return conn != null
    }

    /**
     * Runs a blocking SDK command off the main thread and completes the
     * Result back on it — a MethodChannel Result may only be completed on the
     * main thread, and the SDK may only be called off it.
     */
    private fun dispatch(call: MethodCall, result: MethodChannel.Result) {
        val submitted = runCatching {
            worker.execute {
                try {
                    val value = execute(call)
                    main.post { result.success(value) }
                } catch (e: BandError) {
                    main.post { result.error(e.code, e.message, null) }
                } catch (e: Throwable) {
                    main.post {
                        result.error(
                            "band_error",
                            e.message ?: "Band command failed",
                            null
                        )
                    }
                }
            }
        }.isSuccess

        // The executor is shut down in detach(); a call arriving after that
        // must still be answered or the Dart future never completes.
        if (!submitted) {
            result.error("detached", "The band bridge is shutting down.", null)
        }
    }

    /** A failure with a stable code the Dart layer can branch on. */
    private class BandError(val code: String, message: String) :
        IllegalStateException(message)

    private fun requireConnection(): UteBleConnection =
        connection?.takeIf { client?.isConnected == true }
            ?: throw BandError("not_connected", "Your band is not connected.")

    private fun execute(call: MethodCall): Any? = when (call.method) {
        "isBluetoothEnabled" -> client?.isBluetoothEnable == true

        "startScan" -> startScan(call)

        "stopScan" -> {
            runCatching { client?.cancelScan() }
            null
        }

        "connect" -> connect(call)

        "disconnect" -> {
            runCatching { client?.disconnect() }
            null
        }

        "unbind" -> {
            // Best-effort: tell the band to drop the bond, then forget it.
            runCatching { requireConnection().removeBondDevice(1) }
            runCatching { client?.disconnect() }
            null
        }

        "readDeviceInfo" -> readDeviceInfo()

        "readBattery" -> readBattery()

        "sync" -> sync(
            call.argument<Int>("fromSeconds") ?: 0,
            call.argument<Int>("toSeconds") ?: 0
        )

        "syncTime" -> {
            val conn = requireConnection()
            val clock = TimeClock().apply {
                timeSeconds = call.argument<Int>("epochSeconds")
                    ?: (System.currentTimeMillis() / 1000).toInt()
                val offsetMinutes = call.argument<Int>("timezoneOffsetMinutes")
                    ?: (TimeZone.getDefault().rawOffset / 60000)
                // The SDK models the zone as whole hours plus a minute
                // remainder, which is how half-hour zones such as IST are sent.
                timeZone = offsetMinutes / 60
                minuteOffset = offsetMinutes % 60
            }
            conn.setTimeClock(clock).isSuccess
        }

        "pushProfile" -> {
            val conn = requireConnection()
            val info = UserPhysicalInfo().apply {
                // Dart Gender enum: 0 male, 1 female, 2 other. The band has no
                // "other", so it falls back to the male metabolic model.
                gender = if (call.argument<Int>("gender") == 1) {
                    UserPhysicalInfo.GENDER_FEMALE
                } else {
                    UserPhysicalInfo.GENDER_MALE
                }
                age = call.argument<Int>("age") ?: 30
                setBirthday(
                    call.argument<Int>("birthYear") ?: 1995,
                    call.argument<Int>("birthMonth") ?: 1,
                    call.argument<Int>("birthDay") ?: 1
                )
                height = call.argument<Int>("heightCm") ?: 175
                weight = call.argument<Int>("weightKg") ?: 70
                walkStepLength = call.argument<Int>("walkStepLengthCm") ?: 70
                runStepLength = call.argument<Int>("runStepLengthCm") ?: 95
            }
            val ok = conn.setUserPhysicalInfo(info).isSuccess
            // 0 = metric, 1 = imperial in both the app and the SDK.
            runCatching { conn.setLengthUnits(call.argument<Int>("lengthUnit") ?: 0) }
            runCatching { conn.setTemperatureUnit(call.argument<Int>("temperatureUnit") ?: 0) }
            ok
        }

        "pushGoals" -> {
            val conn = requireConnection()
            val goal = MotionGoalConfig().apply {
                motionType = 0
                goalType = MotionGoalConfig.GOAL_DAY
                goalStep = call.argument<Int>("steps") ?: 10000
                goalCalorie = call.argument<Int>("calories") ?: 500
                goalDistance = call.argument<Int>("distanceMeters") ?: 5000
                goalDuration = call.argument<Int>("activeSeconds") ?: 2700
            }
            conn.setMotionGoal(goal).isSuccess
        }

        "pushAlarms" -> {
            val conn = requireConnection()
            val raw = call.argument<List<Map<String, Any?>>>("alarms").orEmpty()
            val alarms = raw.mapIndexed { index, item ->
                Alarm().apply {
                    this.index = index
                    enable = item["enabled"] as? Boolean ?: true
                    hour = (item["hour"] as? Number)?.toInt() ?: 7
                    minute = (item["minute"] as? Number)?.toInt() ?: 0
                    cycle = toBandWeekMask((item["days"] as? Number)?.toInt() ?: 0)
                }
            }
            conn.setAlarmList(alarms).isSuccess
        }

        "pushDrinkWaterReminder" -> {
            val conn = requireConnection()
            conn.setDrinkWaterRemind(intervalReminder(call)).isSuccess
        }

        "pushSedentaryReminder" -> {
            val conn = requireConnection()
            val remind = ActivityRemind().apply {
                enable = call.argument<Boolean>("enabled") ?: false
                fromTimeHour = call.argument<Int>("startHour") ?: 9
                fromTimeMinute = 0
                toTimeHour = call.argument<Int>("endHour") ?: 21
                toTimeMinute = 0
                remindInterval = call.argument<Int>("intervalMinutes") ?: 60
                cyclePeriod = ActivityRemind.EVERYDAY
            }
            conn.setActivityRemind(remind).isSuccess
        }

        "pushMonitoring" -> {
            val conn = requireConnection()
            val hrOn = call.argument<Boolean>("continuousHeartRate") ?: true
            runCatching { conn.setContinuousHeartRate(hrOn) }
            runCatching {
                conn.setHeartRateInterval(
                    HeartRateIntervalConfig().apply {
                        enable = hrOn
                        interval = call.argument<Int>("heartRateIntervalMinutes") ?: 10
                    }
                )
            }
            runCatching {
                conn.setContinuousBloodOxygen(
                    call.argument<Boolean>("continuousSpo2") ?: false
                )
            }
            runCatching {
                conn.setAutoOxygenInterval(call.argument<Int>("spo2IntervalMinutes") ?: 60)
            }
            runCatching { conn.setAutoStress(call.argument<Boolean>("autoStress") ?: true) }
            runCatching { conn.setSciSleep(call.argument<Boolean>("sciSleep") ?: true) }
            true
        }

        "pushNotificationSettings" -> {
            val conn = requireConnection()
            runCatching {
                conn.setDisconnectRemind(call.argument<Boolean>("disconnectAlert") ?: false)
            }
            runCatching {
                conn.sendFindPhoneSwitchStatus(
                    call.argument<Boolean>("findPhoneEnabled") ?: true
                )
            }
            true
        }

        "findBand" -> requireConnection().setFindWearCmd(1).isSuccess

        "setFindPhoneEnabled" -> requireConnection()
            .sendFindPhoneSwitchStatus(call.argument<Boolean>("enabled") ?: true)
            .isSuccess

        "measureNow" -> requireConnection().oneClickMeasurement().isSuccess

        "factoryReset" -> requireConnection().resetFactory(1).isSuccess

        else -> throw UnsupportedOperationException("Unknown method ${call.method}")
    }

    private fun intervalReminder(call: MethodCall) = DrinkWaterRemindInfo().apply {
        remindSwitch = call.argument<Boolean>("enabled") ?: false
        fromTimeHour = call.argument<Int>("startHour") ?: 9
        fromTimeMinute = 0
        toTimeHour = call.argument<Int>("endHour") ?: 21
        toTimeMinute = 0
        remindInterval = call.argument<Int>("intervalMinutes") ?: 60
    }

    private fun readDeviceInfo(): Map<String, Any?>? {
        val conn = requireConnection()
        val request = DeviceInfoRequest().apply {
            deviceVersion = true
            model = true
            serialNumber = true
            protocolVersion = true
        }
        val response = conn.getDeviceInfo(request)
        if (!response.isSuccess) return null
        val info = response.data as? DeviceInfo ?: return null
        return mapOf(
            "deviceVersion" to info.deviceVersion,
            "model" to info.model,
            "serialNumber" to info.serialNumber,
            "protocolVersion" to info.protocolVersion
        )
    }

    private fun readBattery(): Map<String, Any?>? {
        val response = requireConnection().batteryInfo
        if (!response.isSuccess) return null
        val info = response.data as? BatteryInfo ?: return null
        return mapOf("percents" to info.percents, "status" to info.status)
    }

    /**
     * Pulls every history stream for the window. Individual streams are
     * allowed to fail — a band that does not support stress should still
     * return its steps — so each is wrapped independently.
     */
    private fun sync(fromSeconds: Int, toSeconds: Int): Map<String, Any?> {
        val conn = requireConnection()

        val steps = mutableListOf<Map<String, Any?>>()
        val heartRate = mutableListOf<Map<String, Any?>>()
        val oxygen = mutableListOf<Map<String, Any?>>()
        val stress = mutableListOf<Map<String, Any?>>()
        val sleep = mutableListOf<Map<String, Any?>>()
        val workouts = mutableListOf<Map<String, Any?>>()

        runCatching {
            val response = conn.syncFitnessHistoryData(fromSeconds, toSeconds)
            val data = response.data as? FitnessData
            data?.stepData?.forEach { item ->
                if (item is FitnessStepData) {
                    steps.add(
                        mapOf(
                            "time" to item.time,
                            "step" to item.step,
                            "calories" to item.calories,
                            "distance" to item.distance
                        )
                    )
                }
            }
            data?.heartRateData?.forEach { item ->
                if (item is FitnessHeartRateData) {
                    heartRate.add(
                        mapOf(
                            "time" to item.time,
                            "rate" to item.rate,
                            "restingHeartRate" to item.restingHeartRate,
                            "restingHeartRateV2" to item.restingHeartRateV2,
                            "restingHeartRateV3" to item.restingHeartRateV3,
                            "heartRateMax" to item.heartRateMax,
                            "heartRateAvg" to item.heartRateAvg
                        )
                    )
                }
            }
            data?.oxygenData?.forEach { item ->
                if (item is FitnessOxygenData) {
                    oxygen.add(
                        mapOf("time" to item.time, "oxygenValue" to item.oxygenValue)
                    )
                }
            }
        }

        runCatching {
            val response = conn.syncSleepHistoryData(fromSeconds, toSeconds)
            (response.data as? List<*>)?.forEach { item ->
                if (item is SleepData) {
                    sleep.add(
                        mapOf(
                            "startTime" to item.startTime,
                            "endTime" to item.endTime,
                            "sleepType" to item.sleepType
                        )
                    )
                }
            }
        }

        runCatching {
            val response = conn.syncStressHistoryData(fromSeconds, toSeconds)
            (response.data as? List<*>)?.forEach { item ->
                if (item is StressData) {
                    stress.add(
                        mapOf("time" to item.time, "pressureValue" to item.pressureValue)
                    )
                }
            }
        }

        runCatching {
            val response = conn.syncWorkoutHistoryData(fromSeconds, toSeconds)
            (response.data as? List<*>)?.forEach { item ->
                if (item is WorkoutData) {
                    workouts.add(
                        mapOf(
                            // WorkoutData carries formatted date strings, not
                            // epochs, so normalise here to keep Dart uniform.
                            "startTime" to parseBandDate(item.startTime),
                            "totalTime" to item.duration,
                            "sportsTime" to item.duration,
                            "type" to item.sportsType,
                            "calorie" to item.calories.toInt(),
                            "distance" to item.distance,
                            "step" to item.step,
                            "heartRateAvg" to item.heart,
                            "heartRateMax" to item.maxHeart
                        )
                    )
                }
            }
        }

        return mapOf(
            "steps" to steps,
            "heartRate" to heartRate,
            "oxygen" to oxygen,
            "stress" to stress,
            "sleep" to sleep,
            "workouts" to workouts,
            "battery" to runCatching { readBattery() }.getOrNull(),
            "deviceInfo" to runCatching { readDeviceInfo() }.getOrNull()
        )
    }

    /**
     * Maps the app's Monday-first bit mask (bit 0 = Monday) onto the SDK's
     * Sunday-first mask used by [Alarm.cycle].
     */
    private fun toBandWeekMask(appMask: Int): Int {
        var out = 0
        for (i in 0 until 7) {
            if ((appMask shr i) and 1 == 1) {
                // App Monday(0)..Sunday(6) -> band Sunday(0)..Saturday(6)
                val bandBit = (i + 1) % 7
                out = out or (1 shl bandBit)
            }
        }
        return out
    }

    private fun parseBandDate(value: String?): Int {
        if (value.isNullOrBlank()) return 0
        // Seen as "yyyy-MM-dd HH:mm:ss"; fall back to a plain date.
        for (pattern in arrayOf("yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd")) {
            runCatching {
                val parsed = SimpleDateFormat(pattern, Locale.US).parse(value)
                if (parsed != null) return (parsed.time / 1000).toInt()
            }
        }
        return value.toIntOrNull() ?: 0
    }

    companion object {
        private const val CHANNEL = "astrafit/band"
        private const val STATE_CHANNEL = "astrafit/band/state"
        private const val SCAN_CHANNEL = "astrafit/band/scan"
    }
}
