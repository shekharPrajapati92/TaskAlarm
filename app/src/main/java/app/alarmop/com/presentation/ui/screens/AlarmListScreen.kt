package app.alarmop.com.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.alarmop.com.presentation.presenter.AlarmListPresenter
import app.alarmop.com.presentation.ui.components.AlarmItem
import app.alarmop.com.presentation.view.AlarmListView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmListScreen(
    onNavigateToAddAlarm: () -> Unit,
    onNavigateToEditAlarm: (Long) -> Unit,
    presenter: AlarmListPresenter = viewModel()
) {
    val context = LocalContext.current
    val alarms by presenter.alarms.collectAsState()
    val isLoading by presenter.isLoading.collectAsState()
    val error by presenter.error.collectAsState()
    
    // Create view implementation
    val view = remember {
        object : AlarmListView {
            override fun showAlarmToggled(enabled: Boolean) {
                // Could show a snackbar or toast here
            }
            
            override fun showAlarmDeleted(alarmName: String) {
                // Could show a snackbar here
            }
            
            override fun navigateToAddAlarm() {
                onNavigateToAddAlarm()
            }
            
            override fun navigateToEditAlarm(alarmId: Long) {
                onNavigateToEditAlarm(alarmId)
            }
        }
    }
    
    // Attach view to presenter
    LaunchedEffect(presenter) {
        presenter.attachView(view)
        presenter.loadAlarms()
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
                        text = "Alarms",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { presenter.navigateToAddAlarm() }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Alarm"
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                
                error != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = error!!,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                        Button(onClick = { presenter.clearError() }) {
                            Text("Retry")
                        }
                    }
                }
                
                alarms.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No alarms set",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Tap + to add your first alarm",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
                
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(alarms) { alarm ->
                            AlarmItem(
                                alarm = alarm,
                                onToggle = { enabled ->
                                    presenter.toggleAlarm(alarm.id, enabled)
                                },
                                onEdit = {
                                    presenter.navigateToEditAlarm(alarm.id)
                                },
                                onDelete = {
                                    presenter.deleteAlarm(alarm)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
