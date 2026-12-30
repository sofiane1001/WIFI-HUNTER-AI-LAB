package com.wifihunter.ai

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WifiHunterApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WifiHunterApp() {
    val context = LocalContext.current
    val scanner = remember { WifiScanner(context) }
    var networks by remember { mutableStateOf(emptyList<NetworkInfo>()) }
    var status by remember { mutableStateOf("امنح إذن الموقع وفعّل خدمة الموقع لقراءة نتائج المسح.") }
    var password by remember { mutableStateOf("") }
    var audit by remember { mutableStateOf<PasswordAuditResult?>(null) }
    var simulation by remember { mutableStateOf<LabSimulationResult?>(null) }

    DisposableEffect(scanner) {
        scanner.registerScanResultsListener { updated ->
            networks = scanner.readResults()
            status = if (updated) {
                "اكتمل المسح وتم تحديث النتائج."
            } else {
                "لم يؤكد Android تحديث النتائج؛ نعرض آخر النتائج المتاحة."
            }
        }
        onDispose { scanner.unregisterScanResultsListener() }
    }

    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            status = if (scanner.requestScan()) {
                "أُرسل طلب المسح. انتظر إشعار اكتمال المسح لتحديث القائمة."
            } else {
                networks = scanner.readResults()
                "لم يبدأ مسح جديد (قد يقيّد Android تكرار المسح). نعرض آخر النتائج."
            }
        } else {
            status = "لم يُمنح إذن الموقع. لا يمكن قراءة نتائج Wi-Fi."
        }
    }

    MaterialTheme {
        Scaffold(topBar = {
            TopAppBar(title = {
                Column {
                    Text("WIFI HUNTER AI", fontWeight = FontWeight.Bold)
                    Text("LAB EDITION • v0.1.0", style = MaterialTheme.typography.labelSmall)
                }
            })
        }) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("مختبر تدقيق شبكات Wi-Fi", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("أداة جرد وتحليل تعليمي. لا تنفّذ محاولات دخول أو تخميناً على نقاط الوصول.")
                            Button(onClick = {
                                val permissionName = Manifest.permission.ACCESS_FINE_LOCATION
                                if (ContextCompat.checkSelfPermission(context, permissionName) == PackageManager.PERMISSION_GRANTED) {
                                    status = if (scanner.requestScan()) {
                                        "أُرسل طلب المسح. انتظر إشعار اكتمال المسح لتحديث القائمة."
                                    } else {
                                        networks = scanner.readResults()
                                        "لم يبدأ مسح جديد (قد يقيّد Android تكرار المسح). نعرض آخر النتائج."
                                    }
                                } else permission.launch(permissionName)
                            }, modifier = Modifier.fillMaxWidth()) { Text("مسح شبكات Wi-Fi") }
                            Text(status, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item { Text("الشبكات المكتشفة: ${networks.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                if (networks.isEmpty()) item { Text("لا توجد نتائج بعد. ابدأ المسح بعد منح الصلاحيات المطلوبة.") }
                items(networks) { network ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(network.ssid, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("BSSID: ${network.bssid}")
                            Text("الحماية: ${network.security} • الإشارة: ${network.signalDbm} dBm (${network.signalLabel})")
                            Text("التردد: ${network.frequencyMhz} MHz • الشركة: ${network.vendor}")
                        }
                    }
                }
                item {
                    Card {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("فحص قوة كلمة المرور محلياً", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = password, onValueChange = { password = it; audit = null },
                                label = { Text("أدخل كلمة مرور للاختبار") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(onClick = { audit = PasswordAudit.evaluate(password) }, modifier = Modifier.fillMaxWidth()) {
                                Text("تحليل القوة")
                            }
                            audit?.let { result ->
                                Text("التقييم: ${result.grade} (${result.score}/6)")
                                result.findings.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }
                }
                item {
                    Card {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("محاكاة تخمين محلية", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("تجربة تعليمية على راوتر افتراضي وبيانات ثابتة داخل التطبيق. لا تتصل بأي شبكة حقيقية.")
                            Button(onClick = { simulation = LabSimulator.run() }, modifier = Modifier.fillMaxWidth()) {
                                Text("تشغيل المحاكاة")
                            }
                            simulation?.let { result ->
                                Text("الملف: ${result.profileName}")
                                Text("عدد المحاولات الافتراضية: ${result.attempts}")
                                Text(result.message)
                            }
                        }
                    }
                }
                item {
                    Text("ملاحظة: نتائج المسح تتأثر بإصدار Android وسياسة الجهاز وتقييد تكرار المسح. بعض إصدارات النظام تتطلب تفعيل الموقع.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
