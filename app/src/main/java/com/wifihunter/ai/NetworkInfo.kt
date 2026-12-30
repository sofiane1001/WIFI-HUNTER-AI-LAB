package com.wifihunter.ai

data class NetworkInfo(
    val ssid: String,
    val bssid: String,
    val signalDbm: Int,
    val frequencyMhz: Int,
    val security: String,
    val vendor: String
) {
    val signalLabel: String
        get() = when {
            signalDbm >= -55 -> "ممتاز"
            signalDbm >= -67 -> "جيد"
            signalDbm >= -75 -> "متوسط"
            else -> "ضعيف"
        }
}
