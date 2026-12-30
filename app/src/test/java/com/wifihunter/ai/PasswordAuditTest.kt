package com.wifihunter.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordAuditTest {
    @Test fun commonPasswordIsWeak() {
        val result = PasswordAudit.evaluate("password123")
        assertEquals("ضعيفة", result.grade)
        assertTrue(result.findings.any { it.contains("شائعة") })
    }

    @Test fun longComplexPasswordScoresStrong() {
        val result = PasswordAudit.evaluate("T!mberRiver2026#")
        assertEquals("قوية", result.grade)
    }

    @Test fun blankPasswordRequestsInput() {
        val result = PasswordAudit.evaluate("")
        assertTrue(result.findings.first().contains("أدخل"))
    }
}
