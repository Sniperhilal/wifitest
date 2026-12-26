package com.wifitest

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class ConnectedDevice(
    val ip: String,
    val mac: String,
    val name: String,
    val blocked: Boolean = false
)

object RouterClient {
    // محاولة قراءة جدول الأجهزة من راوتر ZTE الشائع
    suspend fun fetchDevices(routerIp: String = "192.168.1.1"): List<ConnectedDevice> =
        withContext(Dispatchers.IO) {
            val devices = mutableListOf<ConnectedDevice>()
            try {
                // صفحة DHCP الخاصة بـ ZTE H108N
                val url = URL("http://$routerIp/common_page/dhcpinfo.html")
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 4000
                conn.readTimeout = 4000
                if (conn.responseCode == 200) {
                    val html = conn.inputStream.bufferedReader().readText()
                    val regex = Regex("""(\d+\.\d+\.\d+\.\d+).*?([0-9A-Fa-f]{2}(:[0-9A-Fa-f]{2}){5})""")
                    regex.findAll(html).forEach {
                        devices.add(ConnectedDevice(it.groupValues[1], it.groupValues[2], "Device"))
                    }
                }
                conn.disconnect()
            } catch (_: Exception) {}
            devices
        }

    // محاولة حظر جهاز عبر إضافة عنوان MAC إلى قائمة الحظر
    suspend fun blockDevice(mac: String, routerIp: String = "192.168.1.1"): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val url = URL("http://$routerIp/common_page/macfilter.html")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.connectTimeout = 4000
                val body = "mac=$mac&action=block"
                conn.outputStream.use { it.write(body.toByteArray()) }
                conn.responseCode == 200
            } catch (_: Exception) {
                false
            }
        }
}
