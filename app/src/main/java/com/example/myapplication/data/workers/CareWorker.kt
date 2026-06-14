package com.example.myapplication.data.workers

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.myapplication.data.NotificationHelper

class CareWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        NotificationHelper.sendGenericCareReminder(applicationContext)
        return Result.success()
    }
}
