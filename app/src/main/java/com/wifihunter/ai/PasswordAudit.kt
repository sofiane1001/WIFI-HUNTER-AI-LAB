package com.wifihunter.ai

data class PasswordAuditResult(val score: Int, val grade: String, val findings: List<String>)

object PasswordAudit {
    fun evaluate(password: String): PasswordAuditResult {
        val findings = mutableListOf<String>()
        var score = 0
        if (password.length >= 12) score += 2 else findings += "استخدم 12 محرفاً على الأقل."
        if (password.any(Char::isUpperCase)) score++ else findings += "أضف أحرفاً كبيرة."
        if (password.any(Char::isLowerCase)) score++ else findings += "أضف أحرفاً صغيرة."
        if (password.any(Char::isDigit)) score++ else findings += "أضف أرقاماً."
        if (password.any { !it.isLetterOrDigit() }) score++ else findings += "أضف رموزاً خاصة."
        if (password.lowercase() in setOf("password123", "12345678", "admin123", "qwerty123")) {
            score = 0
            findings += "هذه كلمة مرور شائعة جداً."
        }
        val grade = when {
            score >= 5 -> "قوية"
            score >= 3 -> "متوسطة"
            else -> "ضعيفة"
        }
        if (password.isBlank()) findings.add(0, "أدخل كلمة مرور لاختبارها محلياً.")
        return PasswordAuditResult(score, grade, findings)
    }
}
