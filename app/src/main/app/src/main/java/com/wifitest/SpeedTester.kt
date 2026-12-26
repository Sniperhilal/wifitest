package com.wifitest

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class SpeedResult(
    val downloadMbps: Double,
    val pingMs: Long,
    val timestamp: Long = System.currentTimeMillis()
)

object SpeedTester {
    // ملف اختبار 5 ميجابايت من Cloudflare
    private const val TEST_URL = "https://speed.cloudflare.com/__down?bytes=5000000"

    suspend fun runTest(): SpeedResult = withContext(Dispatchers.IO) {
        var ping = 0L
        var mbps = 0.0
        try {
            val startPing = System.currentTimeMillis()
            val pingConn = URL("https://1.1.1.1").openConnection() as HttpURLConnection
            pingConn.connectTimeout = 5000
            pingConn.connect()
            ping = System.currentTimeMillis() - startPing
            pingConn.disconnect()

            val url = URL(TEST_URL)
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 10000
            conn.readTimeout = 15000
            val start = System.currentTimeMillis()
            val stream = conn.inputStream
            val buffer = ByteArray(8192)
            var total = 0L
            var read: Int
            while (stream.read(buffer).also { read = it } != -1) {
                total += read
            }
            val elapsedSec = (System.currentTimeMillis() - start) / 1000.0
            if (elapsedSec > 0) {
                mbps = (total * 8.0 / 1_000_000.0) / elapsedSec
            }
            stream.close()
            conn.disconnect()
        } catch (_: Exception) {}
        SpeedResult(mbps, ping)
    }
}
