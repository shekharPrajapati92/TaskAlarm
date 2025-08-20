package com.alarmapp.domain.usecase

import com.alarmapp.data.repository.AlarmRepository
import com.alarmapp.domain.model.Alarm
import com.alarmapp.service.AlarmScheduler
import com.alarmapp.utils.AlarmUtils
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmUseCase @Inject constructor(
    private val repository: AlarmRepository,
    private val alarmScheduler: AlarmScheduler
) {
    
    fun getAllAlarms(): Flow<List<Alarm>> = repository.getAllAlarms()
    
    fun getEnabledAlarms(): Flow<List<Alarm>> = repository.getEnabledAlarms()
    
    suspend fun getAlarmById(id: Long): Alarm? = repository.getAlarmById(id)
    
    suspend fun saveAlarm(alarm: Alarm): Long {
        val savedId = if (alarm.id == 0L) {
            repository.insertAlarm(alarm)
        } else {
            repository.updateAlarm(alarm)
            alarm.id
        }
        
        if (alarm.isEnabled) {
            val nextAlarmTime = AlarmUtils.calculateNextAlarmTime(alarm)
            repository.updateNextAlarmTime(savedId, nextAlarmTime)
            alarmScheduler.scheduleAlarm(alarm.copy(id = savedId, nextAlarmTime = nextAlarmTime))
        } else {
            alarmScheduler.cancelAlarm(savedId)
        }
        
        return savedId
    }
    
    suspend fun toggleAlarm(id: Long, enabled: Boolean) {
        repository.updateAlarmEnabled(id, enabled)
        
        if (enabled) {
            val alarm = repository.getAlarmById(id)
            alarm?.let {
                val nextAlarmTime = AlarmUtils.calculateNextAlarmTime(it)
                repository.updateNextAlarmTime(id, nextAlarmTime)
                alarmScheduler.scheduleAlarm(it.copy(nextAlarmTime = nextAlarmTime))
            }
        } else {
            alarmScheduler.cancelAlarm(id)
        }
    }
    
    suspend fun deleteAlarm(alarm: Alarm) {
        alarmScheduler.cancelAlarm(alarm.id)
        repository.deleteAlarm(alarm)
    }
    
    suspend fun deleteAlarmById(id: Long) {
        alarmScheduler.cancelAlarm(id)
        repository.deleteAlarmById(id)
    }
    
    suspend fun snoozeAlarm(alarmId: Long, snoozeMinutes: Int = 5) {
        val alarm = repository.getAlarmById(alarmId)
        alarm?.let {
            val snoozeTime = System.currentTimeMillis() + (snoozeMinutes * 60 * 1000)
            repository.updateNextAlarmTime(alarmId, snoozeTime)
            alarmScheduler.scheduleAlarm(it.copy(nextAlarmTime = snoozeTime))
        }
    }
}
