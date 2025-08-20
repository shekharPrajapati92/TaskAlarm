package app.alarmop.com.data.repository

import app.alarmop.com.data.database.AlarmDao
import app.alarmop.com.data.database.AlarmEntity
import app.alarmop.com.domain.model.Alarm
import app.alarmop.com.domain.model.TaskType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmRepository @Inject constructor(
    private val alarmDao: AlarmDao
) {
    
    fun getAllAlarms(): Flow<List<Alarm>> {
        return alarmDao.getAllAlarms().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }
    
    fun getEnabledAlarms(): Flow<List<Alarm>> {
        return alarmDao.getEnabledAlarms().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }
    
    suspend fun getAlarmById(id: Long): Alarm? {
        return alarmDao.getAlarmById(id)?.toDomainModel()
    }
    
    suspend fun insertAlarm(alarm: Alarm): Long {
        return alarmDao.insertAlarm(alarm.toEntity())
    }
    
    suspend fun updateAlarm(alarm: Alarm) {
        alarmDao.updateAlarm(alarm.toEntity())
    }
    
    suspend fun deleteAlarm(alarm: Alarm) {
        alarmDao.deleteAlarm(alarm.toEntity())
    }
    
    suspend fun updateAlarmEnabled(id: Long, enabled: Boolean) {
        alarmDao.updateAlarmEnabled(id, enabled)
    }
    
    suspend fun updateNextAlarmTime(id: Long, nextTime: Long) {
        alarmDao.updateNextAlarmTime(id, nextTime)
    }
    
    suspend fun deleteAlarmById(id: Long) {
        alarmDao.deleteAlarmById(id)
    }
}

// Extension functions for mapping between domain and data models
private fun AlarmEntity.toDomainModel(): Alarm {
    return Alarm(
        id = id,
        hour = hour,
        minute = minute,
        label = label,
        isEnabled = isEnabled,
        repeatDays = if (repeatDays.isBlank()) emptyList() else repeatDays.split(","),
        taskType = taskType,
        taskData = taskData,
        ringtoneUri = ringtoneUri,
        vibrationEnabled = vibrationEnabled,
        createdAt = createdAt,
        nextAlarmTime = nextAlarmTime
    )
}

private fun Alarm.toEntity(): AlarmEntity {
    return AlarmEntity(
        id = id,
        hour = hour,
        minute = minute,
        label = label,
        isEnabled = isEnabled,
        repeatDays = repeatDays.joinToString(","),
        taskType = taskType,
        taskData = taskData,
        ringtoneUri = ringtoneUri,
        vibrationEnabled = vibrationEnabled,
        createdAt = createdAt,
        nextAlarmTime = nextAlarmTime
    )
}
