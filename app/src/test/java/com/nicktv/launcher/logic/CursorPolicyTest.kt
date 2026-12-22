package com.nicktv.launcher.logic

import org.junit.Assert.*
import org.junit.Test

class CursorPolicyTest {
    @Test fun limitsAppsExactly() {
        assertTrue(CursorPolicy.supports("com.android.chrome"))
        assertTrue(CursorPolicy.supports("com.android.vending"))
        assertTrue(CursorPolicy.supports("com.google.android.youtube.tv"))
        assertFalse(CursorPolicy.supports("com.google.android.gms"))
        assertFalse(CursorPolicy.supports("com.android.settings"))
        assertFalse(CursorPolicy.supports("com.android.chrome.fake"))
        assertFalse(CursorPolicy.supports(null))
    }

    @Test fun clampsAndHandlesZeroSize() {
        assertEquals(0f, CursorPolicy.clamp(-20f, 720), 0f)
        assertEquals(719f, CursorPolicy.clamp(800f, 720), 0f)
        assertEquals(32f, CursorPolicy.clamp(32f, 720), 0f)
        assertEquals(0f, CursorPolicy.clamp(20f, 0), 0f)
    }

    @Test fun scalesSpeedAndBoundsHeldAcceleration() {
        assertTrue(CursorPolicy.step(1280, 2, 0) > CursorPolicy.step(1280, 0, 0))
        assertEquals(CursorPolicy.step(1280, 1, 0) * 2f, CursorPolicy.step(2560, 1, 0), .001f)
        assertEquals(CursorPolicy.step(1280, 1, 12), CursorPolicy.step(1280, 1, 500), .001f)
    }
}
