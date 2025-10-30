package com.example.midterm

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.midterm.data.AppDatabase
import com.example.midterm.data.SettingsRepository
import com.example.midterm.data.WordRepository
import com.example.midterm.data.dataStore
import com.example.midterm.worker.ReminderWorker
import java.util.concurrent.TimeUnit

class VocabApplication : Application() {
    private val database by lazy { AppDatabase.getDatabase(this) }
    val wordRepository by lazy { WordRepository(database.wordDao()) }
    val settingsRepository by lazy { SettingsRepository(dataStore) }
    
    override fun onCreate() {
        super.onCreate()
        setupPeriodicReminder()
    }
    
    private fun setupPeriodicReminder() {
        val reminderWork = PeriodicWorkRequestBuilder<ReminderWorker>(
            24, TimeUnit.HOURS
        ).build()
        
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            ReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            reminderWork
        )
    }
}
