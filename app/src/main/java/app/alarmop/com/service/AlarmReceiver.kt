package app.alarmop.com.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("AlarmReceiver", "Alarm received")
        
        val alarmId = intent.getLongExtra("alarm_id", -1)
        val alarmLabel = intent.getStringExtra("alarm_label") ?: ""
        val taskType = intent.getStringExtra("alarm_task_type") ?: ""
        val taskData = intent.getStringExtra("alarm_task_data") ?: ""
        
        if (alarmId != -1L) {
            // Start the alarm service
            val serviceIntent = Intent(context, AlarmService::class.java).apply {
                putExtra("alarm_id", alarmId)
                putExtra("alarm_label", alarmLabel)
                putExtra("alarm_task_type", taskType)
                putExtra("alarm_task_data", taskData)
            }
            
            ContextCompat.startForegroundService(context, serviceIntent)
            
            // Start the ringing activity
            val activityIntent = Intent(context, RingingActivity::class.java).apply {
                putExtra("alarm_id", alarmId)
                putExtra("alarm_label", alarmLabel)
                putExtra("alarm_task_type", taskType)
                putExtra("alarm_task_data", taskData)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            
            context.startActivity(activityIntent)
        }
    }
}
