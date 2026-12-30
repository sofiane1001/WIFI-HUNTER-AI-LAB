package com.wifihunter.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LabSimulatorTest {
    @Test fun simulationRunsOnlyAgainstItsBuiltInDemoProfile() {
        val result = LabSimulator.run()
        assertEquals("Demo Router • WPA2", result.profileName)
        assertEquals(4, result.attempts)
        assertTrue(result.matched)
        assertTrue(result.message.contains("المحاكاة المحلية"))
    }
}
