package com.astrafit.app

import android.app.Application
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
        client = UteBleClient.initialize(this)
        // Keep SDK logging on but do not persist log files to disk.
        LogUtils.setLogEnable(true)
        LogUtils.setPrintEnable(false)
        // Screenless bands identify the phone by user id rather than a
        // confirm-on-device prompt, so user-id pairing must be enabled.
        client?.setSupportUserIdPair(true)
    }

    companion object {
        @JvmStatic
        var client: UteBleClient? = null
            private set
    }
}
