//
// OpenMCX Licence Information : AGPL-3.0-or-later
//

package org.openmcx.client.app.input

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Hardware PTT keys: Samsung XCover (unmanaged and Knox-managed) and the existing vendor broadcasts. */
class PttKeyReceiverTest {
    @Before
    fun clear() = PttKeyReceiver.reset()

    @Test
    fun xcoverKeyPressAndRelease() {
        assertEquals(true, PttKeyReceiver.samsungKey(1015, 1))
        assertEquals(false, PttKeyReceiver.samsungKey(1015, 2))
    }

    @Test
    fun topKeyAndOtherKeysAreNotPtt() {
        assertNull(PttKeyReceiver.samsungKey(1079, 1))
        assertNull(PttKeyReceiver.samsungKey(26, 1))
        assertNull(PttKeyReceiver.samsungKey(1015, 0))
    }

    @Test
    fun knoxCustomIntents() {
        assertEquals(true, KnoxPttKeyReceiver.managedAction("com.virtuser.mcx.action.PTT_PRESS"))
        assertEquals(false, KnoxPttKeyReceiver.managedAction("com.virtuser.mcx.action.PTT_RELEASE"))
        assertNull(KnoxPttKeyReceiver.managedAction("com.vendor.intent.action.PTT_PRESS"))
    }

    @Test
    fun vendorBroadcastsStillWork() {
        assertEquals(true, PttKeyReceiver.plainAction("com.sonim.intent.action.PTT_KEY_DOWN"))
        assertEquals(false, PttKeyReceiver.plainAction("android.intent.action.PTT.up"))
        assertNull(PttKeyReceiver.plainAction(PttKeyReceiver.SAMSUNG_HARD_KEY_REPORT))
    }

    @Test
    fun aRepeatedPressAsksForTheFloorOnce() {
        assertTrue(PttKeyReceiver.shouldDeliver(true))
        assertFalse(PttKeyReceiver.shouldDeliver(true))
        assertTrue(PttKeyReceiver.shouldDeliver(false))
        // A release always goes through, so a lost release never leaves the key stuck.
        assertTrue(PttKeyReceiver.shouldDeliver(false))
        assertTrue(PttKeyReceiver.shouldDeliver(true))
    }
}
