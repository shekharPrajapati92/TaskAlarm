package app.alarmop.com

import android.app.Application
import app.alarmop.com.data.database.AlarmDatabase

class AlarmopApplication : Application() {
    
    val database by lazy { AlarmDatabase.getDatabase(this) }
    
    override fun onCreate() {
        super.onCreate()
    }
}
