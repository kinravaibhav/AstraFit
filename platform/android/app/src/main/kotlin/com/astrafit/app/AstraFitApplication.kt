package com.astrafit.app

import android.app.Application
import android.util.Log
import com.yc.nadalsdk.ble.open.UteBleClient
import com.yc.nadalsdk.log.LogUtils

/**
 * The UTE SDK must be initialised once, from Application.onCreate, before any
 * client call. Doing it lazily from the Flutter engine is not supported by the
 * SDK and leads to a null client on the first bind.
 */
class AstraFitApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // A vendor SDK that throws here would take the whole app down before
        // Flutter ever starts. The app is fully usable without a band, so a
        // failed init degrades to "no band support" rather than a crash —
        // `client` stays null and the bridge reports it as unavailable.
        runCatching {
            client = UteBleClient.initialize(this)
            LogUtils.setLogEnable(true)
            // Do not persist SDK log files to disk.
            LogUtils.setPrintEnable(false)
            // Screenless bands identify the phone by user id rather than a
            // confirm-on-device prompt, so user-id pairing must be enabled.
            client?.setSupportUserIdPair(true)
        }.onFailure {
            Log.e(TAG, "UTE SDK init failed; band features disabled", it)
        }
    }

    companion object {
        private const val TAG = "AstraFit"

        @JvmStatic
        var client: UteBleClient? = null
            private set
    }
}
