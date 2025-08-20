package app.alarmop.com.presentation.view

interface AlarmListView {
    fun showAlarmToggled(enabled: Boolean)
    fun showAlarmDeleted(alarmName: String)
    fun navigateToAddAlarm()
    fun navigateToEditAlarm(alarmId: Long)
}
