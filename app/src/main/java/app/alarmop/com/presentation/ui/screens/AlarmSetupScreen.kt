package app.alarmop.com.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.alarmop.com.domain.model.TaskType
import app.alarmop.com.presentation.presenter.AlarmSetupPresenter
import app.alarmop.com.presentation.view.AlarmSetupView
import com.vanpra.composematerialdialogs.MaterialDialog
import com.vanpra.composematerialdialogs.datetime.time.timepicker
import com.vanpra.composematerialdialogs.rememberMaterialDialogState
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmSetupScreen(
    alarmId: Long? = null,
    onNavigateBack: () -> Unit,
    presenter: AlarmSetupPresenter = viewModel()
) {
    val context = LocalContext.current
    val alarm by presenter.alarm.collectAsState()
    val isLoading by presenter.isLoading.collectAsState()
    val error by presenter.error.collectAsState()
    val isSaving by presenter.isSaving.collectAsState()
    
    var showTimePicker by remember { mutableStateOf(false) }
    val timeDialogState = rememberMaterialDialogState()
    
    // Create view implementation
    val view = remember {
        object : AlarmSetupView {
            override fun showAlarmSaved() {
                // Could show a toast here
            }
            
            override fun navigateBack() {
                onNavigateBack()
            }
        }
    }
    
    // Attach view to presenter
    LaunchedEffect(presenter) {
        presenter.attachView(view)
        presenter.loadAlarm(alarmId)
    }
    
    DisposableEffect(presenter) {
        onDispose {
            presenter.detachView()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (alarmId == null) "Add Alarm" else "Edit Alarm",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { presenter.saveAlarm() },
                        enabled = !isSaving
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Save")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Time Picker
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { timeDialogState.show() }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Time",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = alarm.getFormattedTime(),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                // Label
                OutlinedTextField(
                    value = alarm.label,
                    onValueChange = { presenter.updateLabel(it) },
                    label = { Text("Label") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                // Repeat Days
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Repeat",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        val days = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            days.forEach { day ->
                                val isSelected = alarm.repeatDays.contains(day)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        val newDays = if (isSelected) {
                                            alarm.repeatDays - day
                                        } else {
                                            alarm.repeatDays + day
                                        }
                                        presenter.updateRepeatDays(newDays)
                                    },
                                    label = { Text(day.take(1)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                
                // Task Type Selection
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Dismiss Task",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        TaskType.getAll().forEach { taskType ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = alarm.taskType == taskType,
                                        onClick = { presenter.updateTaskType(taskType) }
                                    )
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = alarm.taskType == taskType,
                                    onClick = { presenter.updateTaskType(taskType) }
                                )
                                Column(
                                    modifier = Modifier.padding(start = 8.dp)
                                ) {
                                    Text(
                                        text = taskType.displayName,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = taskType.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                
                // Vibration Toggle
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Vibration",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Switch(
                            checked = alarm.vibrationEnabled,
                            onCheckedChange = { presenter.updateVibration(it) }
                        )
                    }
                }
                
                // Error Display
                error?.let { errorMessage ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
    
    // Time Picker Dialog
    MaterialDialog(
        dialogState = timeDialogState,
        buttons = {
            positiveButton(text = "Ok")
            negativeButton(text = "Cancel")
        }
    ) {
        timepicker(
            initialTime = LocalTime.of(alarm.hour, alarm.minute),
            title = "Pick a time"
        ) { time ->
            presenter.updateTime(time.hour, time.minute)
        }
    }
}
