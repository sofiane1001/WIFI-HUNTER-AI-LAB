package com.wifihunter.ai

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WifiManager
import androidx.core.content.ContextCompat

class WifiScanner(context: Context) {
    private val appContext = context.applicationContext
    private val wifiManager = appContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    private var scanReceiver: BroadcastReceiver? = null

    fun isWifiEnabled(): Boolean = wifiManager.isWifiEnabled

    /**
     * Register before requesting a scan. The callback runs when Android reports
     * that scan results are available; updated=false means Android returned
     * cached/unchanged results or the scan did not complete successfully.
     */
    fun registerScanResultsListener(onResults: (updated: Boolean) -> Unit) {
        unregisterScanResultsListener()
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == WifiManager.SCAN_RESULTS_AVAILABLE_ACTION) {
                    val updated = intent.getBooleanExtra(
                        WifiManager.EXTRA_RESULTS_UPDATED,
                        false
                    )
                    onResults(updated)
                }
            }
        }
        scanReceiver = receiver
        ContextCompat.registerReceiver(
            appContext,
            receiver,
            IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION),
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    fun unregisterScanResultsListener() {
        scanReceiver?.let { receiver ->
            runCatching { appContext.unregisterReceiver(receiver) }
        }
        scanReceiver = null
    }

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
