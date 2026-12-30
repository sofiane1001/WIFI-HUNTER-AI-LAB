package com.wifihunter.ai

import android.content.Context
import android.net.wifi.WifiManager
import android.os.Build

class WifiScanner(context: Context) {
    private val appContext = context.applicationContext
    private val wifiManager = appContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    fun isWifiEnabled(): Boolean = wifiManager.isWifiEnabled

    @Suppress("DEPRECATION")
    fun requestScan(): Boolean = wifiManager.startScan()

    @Suppress("DEPRECATION")
    fun readResults(): List<NetworkInfo> =
        wifiManager.scanResults
            .filter { it.SSID.isNotBlank() && it.BSSID.isNotBlank() }
            .distinctBy { it.BSSID }
            .sortedByDescending { it.level }
            .map { result ->
                NetworkInfo(
                    ssid = result.SSID,
                    bssid = result.BSSID,
                    signalDbm = result.level,
                    frequencyMhz = result.frequency,
                    security = securityLabel(result.capabilities),
                    vendor = VendorLookup.fromBssid(result.BSSID)
                )
            }

    private fun securityLabel(capabilities: String): String = when {
        capabilities.contains("SAE", true) -> "WPA3"
        capabilities.contains("WPA2", true) -> "WPA2"
        capabilities.contains("WPA", true) -> "WPA"
        capabilities.contains("WEP", true) -> "WEP — قديم وغير موصى به"
        capabilities.contains("OWE", true) -> "Enhanced Open"
        else -> "مفتوحة / غير محددة"
    }
}
