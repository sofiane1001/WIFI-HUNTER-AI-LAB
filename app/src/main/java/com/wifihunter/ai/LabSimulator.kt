package com.wifihunter.ai

data class LabSimulationResult(
    val profileName: String,
    val attempts: Int,
    val matched: Boolean,
    val message: String
)

/**
 * A deterministic, offline teaching exercise.
 * This class has no Android Wi-Fi APIs and cannot contact an access point.
 */
object LabSimulator {
    private const val DEMO_PROFILE = "Demo Router • WPA2"
    private const val DEMO_SECRET = "Lab-Demo-2026!"

    fun run(): LabSimulationResult {
        val classroomCandidates = listOf(
            "admin123",
            "password123",
            "welcome2025",
            "Lab-Demo-2026!"
        )
        val matchIndex = classroomCandidates.indexOfFirst { it == DEMO_SECRET }
        return LabSimulationResult(
            profileName = DEMO_PROFILE,
            attempts = if (matchIndex >= 0) matchIndex + 1 else classroomCandidates.size,
            matched = matchIndex >= 0,
            message = if (matchIndex >= 0) {
                "تم العثور على كلمة المرور التجريبية داخل المحاكاة المحلية فقط."
            } else {
                "لم تُطابق قائمة التدريب كلمة المرور التجريبية."
            }
        )
    }
}
