//
// OpenMCX Licence Information : AGPL-3.0-or-later
//

package org.openmcx.client.app.input

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.openmcx.client.app.Engine

/**
 * PTT from outside the app: the broadcasts rugged handsets send for their PTT key, and this
 * app's own actions (used by accessories and by the lab tests). A press requests the floor
 * in the active call; a release releases it.
 *
 * Samsung XCover (unmanaged, no Knox licence): with this app chosen under Settings > Advanced
 * features > XCover key > "Control XCover key with app", the framework sends
 * [SAMSUNG_HARD_KEY_REPORT] with the key code and press/release in extras. The app is listed
 * there because of the HARD_KEY_PRESS meta-data in the manifest.
 */
class PttKeyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pressed = if (action == SAMSUNG_HARD_KEY_REPORT) {
            samsungKey(
                intent.getIntExtra(EXTRA_KEY_CODE, -1),
                intent.getIntExtra(EXTRA_REPORT_TYPE_NEW, intent.getIntExtra(EXTRA_REPORT_TYPE, -1)),
            )
        } else {
            plainAction(action)
        } ?: return
        deliver(pressed, "broadcast $action")
    }

    companion object {
        val DOWN = setOf("android.intent.action.PTT.down", "com.sonim.intent.action.PTT_KEY_DOWN", "org.openmcx.client.action.PTT_DOWN")
        val UP = setOf("android.intent.action.PTT.up", "com.sonim.intent.action.PTT_KEY_UP", "org.openmcx.client.action.PTT_UP")

        const val SAMSUNG_HARD_KEY_REPORT = "com.samsung.android.knox.intent.action.HARD_KEY_REPORT"
        const val EXTRA_KEY_CODE = "com.samsung.android.knox.intent.extra.KEY_CODE"
        const val EXTRA_REPORT_TYPE = "com.samsung.android.knox.intent.extra.KEY_REPORT_TYPE"
        const val EXTRA_REPORT_TYPE_NEW = "com.samsung.android.knox.intent.extra.KEY_REPORT_TYPE_NEW"

        /** Samsung key codes: the XCover (PTT) key and the Top (emergency) key of the XCover Pro. */
        const val SAMSUNG_KEYCODE_PTT = 1015
        const val SAMSUNG_KEYCODE_EMERGENCY = 1079
        const val SAMSUNG_KEY_DOWN = 1
        const val SAMSUNG_KEY_UP = 2

        /** true for a press, false for a release, null for anything that is not PTT. */
        fun plainAction(action: String): Boolean? = when (action) {
            in DOWN -> true
            in UP -> false
            else -> null
        }

        /**
         * The Samsung report as PTT. Only the XCover key is PTT; the Top key is left alone so that a
         * knock on it cannot raise an emergency.
         */
        fun samsungKey(keyCode: Int, reportType: Int): Boolean? {
            if (keyCode != SAMSUNG_KEYCODE_PTT) return null
            return when (reportType) {
                SAMSUNG_KEY_DOWN -> true
                SAMSUNG_KEY_UP -> false
                else -> null
            }
        }

        /** Whether the key is held, so that a repeated press (key repeat, two broadcasts) asks for the floor once. */
        @Volatile private var held = false

        /**
         * Whether [pressed] should go to the engine. A press while held is dropped; a release always goes, so a
         * lost release cannot leave the key stuck (a release with no call does nothing in the engine).
         */
        @Synchronized
        fun shouldDeliver(pressed: Boolean): Boolean {
            if (pressed && held) return false
            held = pressed
            return true
        }

        fun deliver(pressed: Boolean, source: String) {
            if (shouldDeliver(pressed)) Engine.ptt(pressed = pressed, source = source)
        }

        /** For tests. */
        fun reset() { held = false }
    }
}
