package app.alarmop.com.presentation.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.alarmop.com.domain.model.Alarm
import app.alarmop.com.domain.usecase.AlarmUseCase
import app.alarmop.com.presentation.view.AlarmListView
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class AlarmListPresenter @Inject constructor(
    private val alarmUseCase: AlarmUseCase
) : ViewModel() {
    
    private var view: AlarmListView? = null
    
    private val _alarms = MutableStateFlow<List<Alarm>>(emptyList())
    val alarms: StateFlow<List<Alarm>> = _alarms.asStateFlow()
    
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    fun attachView(view: AlarmListView) {
        this.view = view
    }
    
    fun detachView() {
        this.view = null
    }
    
    fun loadAlarms() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                
                alarmUseCase.getAllAlarms().collect { alarmList ->
                    _alarms.value = alarmList
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = "Failed to load alarms: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    
    fun toggleAlarm(alarmId: Long, enabled: Boolean) {
        viewModelScope.launch {
            try {
                alarmUseCase.toggleAlarm(alarmId, enabled)
                view?.showAlarmToggled(enabled)
            } catch (e: Exception) {
                _error.value = "Failed to toggle alarm: ${e.message}"
            }
        }
    }
    
    fun deleteAlarm(alarm: Alarm) {
        viewModelScope.launch {
            try {
                alarmUseCase.deleteAlarm(alarm)
                view?.showAlarmDeleted(alarm.label.ifEmpty { "Alarm" })
            } catch (e: Exception) {
                _error.value = "Failed to delete alarm: ${e.message}"
            }
        }
    }
    
    fun navigateToAddAlarm() {
        view?.navigateToAddAlarm()
    }
    
    fun navigateToEditAlarm(alarmId: Long) {
        view?.navigateToEditAlarm(alarmId)
    }
    
    fun clearError() {
        _error.value = null
    }
}
