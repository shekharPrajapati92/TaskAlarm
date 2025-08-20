package app.alarmop.com.utils

import app.alarmop.com.domain.model.Alarm
import java.util.*

object AlarmUtils {
    
    fun calculateNextAlarmTime(alarm: Alarm): Long {
        val calendar = Calendar.getInstance()
        val currentTime = calendar.timeInMillis
        
        // Set the alarm time for today
        calendar.set(Calendar.HOUR_OF_DAY, alarm.hour)
        calendar.set(Calendar.MINUTE, alarm.minute)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        // If it's a one-time alarm
        if (alarm.repeatDays.isEmpty()) {
            // If the time has already passed today, set it for tomorrow
            if (calendar.timeInMillis <= currentTime) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            return calendar.timeInMillis
        }
        
        // For repeating alarms, find the next occurrence
        val dayOfWeekMap = mapOf(
            "MON" to Calendar.MONDAY,
            "TUE" to Calendar.TUESDAY,
            "WED" to Calendar.WEDNESDAY,
            "THU" to Calendar.THURSDAY,
            "FRI" to Calendar.FRIDAY,
            "SAT" to Calendar.SATURDAY,
            "SUN" to Calendar.SUNDAY
        )
        
        val repeatDaysAsCalendarDays = alarm.repeatDays.mapNotNull { dayOfWeekMap[it] }
        
        // Check if alarm should trigger today
        val currentDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        if (repeatDaysAsCalendarDays.contains(currentDayOfWeek) && calendar.timeInMillis > currentTime) {
            return calendar.timeInMillis
        }
        
        // Find the next day when the alarm should trigger
        var nextAlarmTime: Long? = null
        
        // Check the next 7 days
        for (i in 1..7) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            
            if (repeatDaysAsCalendarDays.contains(dayOfWeek)) {
                nextAlarmTime = calendar.timeInMillis
                break
            }
        }
        
        return nextAlarmTime ?: (currentTime + 24 * 60 * 60 * 1000) // Default to 24 hours from now
    }
    
    fun formatTimeUntilAlarm(alarmTime: Long): String {
        val currentTime = System.currentTimeMillis()
        val timeDifference = alarmTime - currentTime
        
        if (timeDifference <= 0) {
            return "Alarm time has passed"
        }
        
        val hours = timeDifference / (1000 * 60 * 60)
        val minutes = (timeDifference % (1000 * 60 * 60)) / (1000 * 60)
        
        return when {
            hours == 0L -> "in $minutes minute${if (minutes != 1L) "s" else ""}"
            minutes == 0L -> "in $hours hour${if (hours != 1L) "s" else ""}"
            else -> "in $hours hour${if (hours != 1L) "s" else ""} and $minutes minute${if (minutes != 1L) "s" else ""}"
        }
    }
    
    fun isAlarmTimeValid(hour: Int, minute: Int): Boolean {
        return hour in 0..23 && minute in 0..59
    }
}
