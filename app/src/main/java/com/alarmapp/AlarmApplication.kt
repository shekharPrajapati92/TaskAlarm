package com.alarmapp

import android.app.Application
import com.alarmapp.data.database.AlarmDatabase

class AlarmApplication : Application() {
    
    val database by lazy { AlarmDatabase.getDatabase(this) }
    
    override fun onCreate() {
        super.onCreate()
    }
}
