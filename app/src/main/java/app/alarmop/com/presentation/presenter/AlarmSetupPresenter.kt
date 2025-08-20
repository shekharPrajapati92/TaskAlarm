package app.alarmop.com.presentation.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.alarmop.com.domain.model.Alarm
import app.alarmop.com.domain.model.TaskType
import app.alarmop.com.domain.usecase.AlarmUseCase
import app.alarmop.com.presentation.view.AlarmSetupView
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class AlarmSetupPresenter @Inject constructor(
    private val alarmUseCase: AlarmUseCase
) : ViewModel() {
    
    private var view: AlarmSetupView? = null
    
    private val _alarm = MutableStateFlow(
        Alarm(
            hour = 7,
            minute = 0,
            label = "",
            isEnabled = true,
            repeatDays = emptyList(),
            taskType = TaskType.MATH,
            taskData = "",
            ringtoneUri = "",
            vibrationEnabled = true
        )
    )
    val alarm: StateFlow<Alarm> = _alarm.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()
    
    fun attachView(view: AlarmSetupView) {
        this.view = view
    }
    
    fun detachView() {
        this.view = null
    }
    
    fun loadAlarm(alarmId: Long?) {
        if (alarmId == null || alarmId == 0L) return
        
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                
                val existingAlarm = alarmUseCase.getAlarmById(alarmId)
                if (existingAlarm != null) {
                    _alarm.value = existingAlarm
                } else {
                    _error.value = "Alarm not found"
                }
            } catch (e: Exception) {
                _error.value = "Failed to load alarm: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun updateTime(hour: Int, minute: Int) {
        _alarm.value = _alarm.value.copy(hour = hour, minute = minute)
    }
    
    fun updateLabel(label: String) {
        _alarm.value = _alarm.value.copy(label = label)
    }
    
    fun updateRepeatDays(days: List<String>) {
        _alarm.value = _alarm.value.copy(repeatDays = days)
    }
    
    fun updateTaskType(taskType: TaskType) {
        _alarm.value = _alarm.value.copy(taskType = taskType, taskData = "")
    }
    
    fun updateTaskData(data: String) {
        _alarm.value = _alarm.value.copy(taskData = data)
    }
    
    fun updateRingtone(uri: String) {
        _alarm.value = _alarm.value.copy(ringtoneUri = uri)
    }
    
    fun updateVibration(enabled: Boolean) {
        _alarm.value = _alarm.value.copy(vibrationEnabled = enabled)
    }
    
    fun saveAlarm() {
        viewModelScope.launch {
            try {
                _isSaving.value = true
                _error.value = null
                
                val currentAlarm = _alarm.value
                
                // Validate alarm data
                if (!validateAlarm(currentAlarm)) return@launch
                
                val savedId = alarmUseCase.saveAlarm(currentAlarm)
                view?.showAlarmSaved()
                view?.navigateBack()
                
            } catch (e: Exception) {
                _error.value = "Failed to save alarm: ${e.message}"
            } finally {
                _isSaving.value = false
            }
        }
    }
    
    private fun validateAlarm(alarm: Alarm): Boolean {
        when (alarm.taskType) {
            TaskType.QR_SCAN -> {
                if (alarm.taskData.isBlank()) {
                    _error.value = "Please scan a QR code for the task"
                    return false
                }
            }
            TaskType.PHOTO -> {
                if (alarm.taskData.isBlank()) {
                    _error.value = "Please capture a reference photo for the task"
                    return false
                }
            }
            else -> {
                // MATH and SHAKE tasks don't require additional validation
            }
        }
        return true
    }
    
    fun clearError() {
        _error.value = null
    }
}
