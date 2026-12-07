//
// OpenMCX Licence Information : AGPL-3.0-or-later
//

package org.openmcx.client.app.input

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * PTT from a managed Samsung key mapping (Knox Service Plugin or Knox Configure, licence needed).
 * In the KSP policy: Device key mapping > XCover key, package com.virtuser.mcx, Use Samsung Intent
 * false, key press [ACTION_PRESS], key release [ACTION_RELEASE].
 *
 * The receiver is guarded in the manifest by KNOX_CUSTOM_SETTING, a platform-signature permission,
 * so only Knox can send these; no other app can key the radio through them.
 */
class KnoxPttKeyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pressed = managedAction(intent.action ?: return) ?: return
        PttKeyReceiver.deliver(pressed, "knox ${intent.action}")
    }

    companion object {
        const val ACTION_PRESS = "com.virtuser.mcx.action.PTT_PRESS"
        const val ACTION_RELEASE = "com.virtuser.mcx.action.PTT_RELEASE"

        fun managedAction(action: String): Boolean? = when (action) {
            ACTION_PRESS -> true
            ACTION_RELEASE -> false
            else -> null
        }
    }
}
