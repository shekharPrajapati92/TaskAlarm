package app.alarmop.com.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.alarmop.com.domain.model.TaskType
import app.alarmop.com.presentation.presenter.RingingPresenter
import app.alarmop.com.presentation.ui.components.MathTaskComponent
import app.alarmop.com.presentation.ui.components.ShakeTaskComponent
import app.alarmop.com.presentation.ui.components.QRTaskComponent
import app.alarmop.com.presentation.ui.components.PhotoTaskComponent
import app.alarmop.com.presentation.view.RingingView

@Composable
fun RingingScreen(
    alarmId: Long,
    onDismissAlarm: () -> Unit,
    presenter: RingingPresenter = viewModel()
) {
    val context = LocalContext.current
    val alarm by presenter.alarm.collectAsState()
    val mathTask by presenter.mathTask.collectAsState()
    val shakeTask by presenter.shakeTask.collectAsState()
    val isTaskCompleted by presenter.isTaskCompleted.collectAsState()
    val error by presenter.error.collectAsState()
    
    // Create view implementation
    val view = remember {
        object : RingingView {
            override fun onTaskCompleted() {
                // Task completed, alarm can be dismissed
            }
            
            override fun dismissAlarm() {
                onDismissAlarm()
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
    
    // Dismiss alarm when task is completed
    LaunchedEffect(isTaskCompleted) {
        if (isTaskCompleted) {
            kotlinx.coroutines.delay(1000) // Show success state briefly
            presenter.dismissAlarm()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Alarm Time Display
            alarm?.let { alarmData ->
                Text(
                    text = alarmData.getFormattedTime(),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                    textAlign = TextAlign.Center
                )
                
                if (alarmData.label.isNotBlank()) {
                    Text(
                        text = alarmData.label,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Task Component
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Complete the task to stop the alarm",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        
                        when (alarmData.taskType) {
                            TaskType.MATH -> {
                                mathTask?.let { task ->
                                    MathTaskComponent(
                                        task = task,
                                        onAnswerSubmit = { answer ->
                                            presenter.submitMathAnswer(answer)
                                        }
                                    )
                                }
                            }
                            
                            TaskType.SHAKE -> {
                                ShakeTaskComponent(
                                    task = shakeTask,
                                    onShakeDetected = {
                                        presenter.onShakeDetected()
                                    }
                                )
                            }
                            
                            TaskType.QR_SCAN -> {
                                QRTaskComponent(
                                    onQRScanned = { code ->
                                        presenter.validateQRCode(code)
                                    }
                                )
                            }
                            
                            TaskType.PHOTO -> {
                                PhotoTaskComponent(
                                    referenceImagePath = alarmData.taskData,
                                    onPhotoTaken = { photoPath ->
                                        presenter.validatePhoto(photoPath)
                                    }
                                )
                            }
                        }
                    }
                }
                
                // Error Display
                error?.let { errorMessage ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = errorMessage,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { presenter.clearError() }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Retry",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Snooze Button
                OutlinedButton(
                    onClick = { presenter.snoozeAlarm() },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text("Snooze 5 min")
                }
            }
        }
        
        // Task Completed Overlay
        if (isTaskCompleted) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Green.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✓",
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.Green
                        )
                    }
                    Text(
                        text = "Task Completed!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                    Text(
                        text = "Alarm will stop in a moment...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}
