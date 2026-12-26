package com.wifitest

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class AlertWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val result = SpeedTester.runTest()
        // حفظ القياس ومقارنته بالمعدل الطبيعي
        val prefs = applicationContext.getSharedPreferences("wifi_prefs", Context.MODE_PRIVATE)
        val baseline = prefs.getFloat("baseline", 0f)
        if (baseline == 0f) {
            prefs.edit().putFloat("baseline", result.downloadMbps.toFloat()).apply()
        } else if (result.downloadMbps < baseline * 0.6) {
            // إرسال إشعار بطء (يمكن تفعيله لاحقاً)
        }
        return Result.success()
    }
}
