package app.alarmop.com.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import app.alarmop.com.domain.model.TaskType

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val isEnabled: Boolean = true,
    val repeatDays: String = "", // Comma-separated days: "MON,TUE,WED"
    val taskType: TaskType = TaskType.MATH,
    val taskData: String = "", // Store task-specific data (QR code content, photo path, etc.)
    val ringtoneUri: String = "",
    val vibrationEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val nextAlarmTime: Long = 0
)
