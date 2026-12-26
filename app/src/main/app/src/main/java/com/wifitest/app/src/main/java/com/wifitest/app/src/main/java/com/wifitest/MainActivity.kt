package com.wifitest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    WiFiTestApp()
                }
            }
        }
    }
}

@Composable
fun WiFiTestApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("الرئيسية", "الأجهزة", "الإعدادات")

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {},
                        label = { Text(title) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> HomeScreen()
                1 -> DevicesScreen()
                2 -> SettingsScreen()
            }
        }
    }
}

@Composable
fun HomeScreen() {
    val scope = rememberCoroutineScope()
    var result by remember { mutableStateOf<SpeedResult?>(null) }
    var loading by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("حالة الإنترنت", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("السرعة الحالية", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = result?.let { "${"%.1f".format(it.downloadMbps)} Mbps" } ?: "-- Mbps",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text("Ping: ${result?.pingMs ?: "--"} ms")
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                loading = true
                scope.launch {
                    result = SpeedTester.runTest()
                    loading = false
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (loading) "جاري الفحص..." else "فحص السرعة الآن")
        }
    }
}

@Composable
fun DevicesScreen() {
    val scope = rememberCoroutineScope()
    var devices by remember { mutableStateOf<List<ConnectedDevice>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("الأجهزة المتصلة بالراوتر", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                loading = true
                scope.launch {
                    devices = RouterClient.fetchDevices()
                    loading = false
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (loading) "جاري القراءة..." else "قراءة الأجهزة من الراوتر")
        }

        Spacer(Modifier.height(12.dp))
        if (devices.isEmpty() && !loading) {
            Text("لا توجد بيانات. تأكد من الاتصال بالراوتر.")
        } else {
            LazyColumn {
                items(devices) { d ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(d.name, style = MaterialTheme.typography.titleMedium)
                                Text("${d.ip} - ${d.mac}")
                            }
                            OutlinedButton(onClick = {
                                scope.launch {
                                    RouterClient.blockDevice(d.mac)
                                }
                            }) {
                                Text("حظر")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("الإعدادات", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        Text("عنوان الراوتر الافتراضي: 192.168.1.1")
        Text("مدة الفحص الدوري: 60 دقيقة")
    }
}
