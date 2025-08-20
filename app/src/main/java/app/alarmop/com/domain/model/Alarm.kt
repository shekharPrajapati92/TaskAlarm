package app.alarmop.com.domain.model

data class Alarm(
    val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val isEnabled: Boolean = true,
    val repeatDays: List<String> = emptyList(), // ["MON", "TUE", "WED", etc.]
    val taskType: TaskType = TaskType.MATH,
    val taskData: String = "", // Store task-specific data
    val ringtoneUri: String = "",
    val vibrationEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val nextAlarmTime: Long = 0
) {
    fun getTimeString(): String {
        val hourStr = if (hour < 10) "0$hour" else hour.toString()
        val minuteStr = if (minute < 10) "0$minute" else minute.toString()
        return "$hourStr:$minuteStr"
    }
    
    fun getFormattedTime(): String {
        val amPm = if (hour >= 12) "PM" else "AM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val minuteStr = if (minute < 10) "0$minute" else minute.toString()
        return "$displayHour:$minuteStr $amPm"
    }
    
    fun getRepeatDaysText(): String {
        return when {
            repeatDays.isEmpty() -> "Once"
            repeatDays.size == 7 -> "Every day"
            repeatDays.containsAll(listOf("MON", "TUE", "WED", "THU", "FRI")) && 
                    !repeatDays.contains("SAT") && !repeatDays.contains("SUN") -> "Weekdays"
            repeatDays.containsAll(listOf("SAT", "SUN")) && repeatDays.size == 2 -> "Weekends"
            else -> repeatDays.joinToString(", ")
        }
    }
}
