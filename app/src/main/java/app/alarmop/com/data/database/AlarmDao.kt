package app.alarmop.com.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmDao {
    
    @Query("SELECT * FROM alarms ORDER BY hour, minute")
    fun getAllAlarms(): Flow<List<AlarmEntity>>
    
    @Query("SELECT * FROM alarms WHERE isEnabled = 1")
    fun getEnabledAlarms(): Flow<List<AlarmEntity>>
    
    @Query("SELECT * FROM alarms WHERE id = :id")
    suspend fun getAlarmById(id: Long): AlarmEntity?
    
    @Insert
    suspend fun insertAlarm(alarm: AlarmEntity): Long
    
    @Update
    suspend fun updateAlarm(alarm: AlarmEntity)
    
    @Delete
    suspend fun deleteAlarm(alarm: AlarmEntity)
    
    @Query("UPDATE alarms SET isEnabled = :enabled WHERE id = :id")
    suspend fun updateAlarmEnabled(id: Long, enabled: Boolean)
    
    @Query("UPDATE alarms SET nextAlarmTime = :nextTime WHERE id = :id")
    suspend fun updateNextAlarmTime(id: Long, nextTime: Long)
    
    @Query("DELETE FROM alarms WHERE id = :id")
    suspend fun deleteAlarmById(id: Long)
}
