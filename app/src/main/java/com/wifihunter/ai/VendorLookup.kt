package com.wifihunter.ai

object VendorLookup {
    private val prefixes = mapOf(
        "F4:F2:6D" to "TP-Link (مثال OUI)",
        "C8:3A:35" to "Huawei (مثال OUI)",
        "8C:DE:F9" to "ZTE (مثال OUI)",
        "14:CC:20" to "D-Link (مثال OUI)",
        "C4:6E:1F" to "Tenda (مثال OUI)",
        "4C:5E:0C" to "MikroTik (مثال OUI)",
        "A4:2B:B0" to "Zyxel (مثال OUI)"
    )

    fun fromBssid(bssid: String): String {
        val prefix = bssid.uppercase().split(":").take(3).joinToString(":")
        return prefixes[prefix] ?: "غير معروف — يلزم تحديث قاعدة OUI"
    }
}
