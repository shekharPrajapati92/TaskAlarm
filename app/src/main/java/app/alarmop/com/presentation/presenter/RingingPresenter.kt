package app.alarmop.com.presentation.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.alarmop.com.domain.model.Alarm
import app.alarmop.com.domain.model.MathTask
import app.alarmop.com.domain.model.ShakeTask
import app.alarmop.com.domain.model.TaskType
import app.alarmop.com.domain.usecase.AlarmUseCase
import app.alarmop.com.presentation.view.RingingView
import app.alarmop.com.utils.TaskValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class RingingPresenter @Inject constructor(
    private val alarmUseCase: AlarmUseCase,
    private val taskValidator: TaskValidator
) : ViewModel() {
    
    private var view: RingingView? = null
    
    private val _alarm = MutableStateFlow<Alarm?>(null)
    val alarm: StateFlow<Alarm?> = _alarm.asStateFlow()
    
    private val _mathTask = MutableStateFlow<MathTask?>(null)
    val mathTask: StateFlow<MathTask?> = _mathTask.asStateFlow()
    
    private val _shakeTask = MutableStateFlow(ShakeTask())
    val shakeTask: StateFlow<ShakeTask> = _shakeTask.asStateFlow()
    
    private val _isTaskCompleted = MutableStateFlow(false)
    val isTaskCompleted: StateFlow<Boolean> = _isTaskCompleted.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    fun attachView(view: RingingView) {
        this.view = view
    }
    
    fun detachView() {
        this.view = null
    }
    
    fun loadAlarm(alarmId: Long) {
        viewModelScope.launch {
            try {
                val alarm = alarmUseCase.getAlarmById(alarmId)
                if (alarm != null) {
                    _alarm.value = alarm
                    initializeTask(alarm.taskType)
                } else {
                    _error.value = "Alarm not found"
                }
            } catch (e: Exception) {
                _error.value = "Failed to load alarm: ${e.message}"
            }
        }
    }
    
    private fun initializeTask(taskType: TaskType) {
        when (taskType) {
            TaskType.MATH -> {
                _mathTask.value = MathTask.generateRandom()
            }
            TaskType.SHAKE -> {
                _shakeTask.value = ShakeTask()
            }
            TaskType.QR_SCAN -> {
                // QR scanning will be handled in the UI
            }
            TaskType.PHOTO -> {
                // Photo comparison will be handled in the UI
            }
        }
    }
    
    fun submitMathAnswer(answer: Int) {
        val currentTask = _mathTask.value
        if (currentTask != null) {
            if (answer == currentTask.answer) {
                completeTask()
            } else {
                _error.value = "Incorrect answer. Try again!"
                // Generate new math problem
                _mathTask.value = MathTask.generateRandom()
            }
        }
    }
    
    fun onShakeDetected() {
        val currentTask = _shakeTask.value
        val updatedTask = currentTask.copy(currentShakes = currentTask.currentShakes + 1)
        _shakeTask.value = updatedTask
        
        if (updatedTask.isCompleted) {
            completeTask()
        }
    }
    
    fun validateQRCode(scannedCode: String) {
        val alarm = _alarm.value
        if (alarm != null && taskValidator.validateQRCode(scannedCode, alarm.taskData)) {
            completeTask()
        } else {
            _error.value = "Invalid QR code. Please scan the correct code."
        }
    }
    
    fun validatePhoto(capturedPhotoPath: String) {
        viewModelScope.launch {
            try {
                val alarm = _alarm.value
                if (alarm != null) {
                    val isValid = taskValidator.validatePhoto(capturedPhotoPath, alarm.taskData)
                    if (isValid) {
                        completeTask()
                    } else {
                        _error.value = "Photo doesn't match. Please try again."
                    }
                }
            } catch (e: Exception) {
                _error.value = "Failed to validate photo: ${e.message}"
            }
        }
    }
    
    private fun completeTask() {
        _isTaskCompleted.value = true
        view?.onTaskCompleted()
    }
    
    fun dismissAlarm() {
        viewModelScope.launch {
            try {
                val alarm = _alarm.value
                if (alarm != null) {
                    // Schedule next occurrence if it's a repeating alarm
                    if (alarm.repeatDays.isNotEmpty()) {
                        alarmUseCase.saveAlarm(alarm)
                    }
                }
                view?.dismissAlarm()
            } catch (e: Exception) {
                _error.value = "Failed to dismiss alarm: ${e.message}"
            }
        }
    }
    
    fun snoozeAlarm(minutes: Int = 5) {
        viewModelScope.launch {
            try {
                val alarm = _alarm.value
                if (alarm != null) {
                    alarmUseCase.snoozeAlarm(alarm.id, minutes)
                    view?.dismissAlarm()
                }
            } catch (e: Exception) {
                _error.value = "Failed to snooze alarm: ${e.message}"
            }
        }
    }
    
    fun clearError() {
        _error.value = null
    }
}
