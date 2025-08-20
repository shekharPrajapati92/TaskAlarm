package app.alarmop.com.service

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.rememberNavController
import app.alarmop.com.presentation.navigation.AlarmNavigation
import app.alarmop.com.presentation.navigation.AlarmScreen
import app.alarmop.com.ui.theme.AlarmAppTheme

class RingingActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Make activity show on lock screen
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        
        val alarmId = intent.getLongExtra("alarm_id", -1)
        
        setContent {
            AlarmAppTheme {
                Surface(
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    AlarmNavigation(
                        navController = navController,
                        startDestination = AlarmScreen.AlarmRinging.createRoute(alarmId)
                    )
                }
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Stop the alarm service when activity is destroyed
        stopService(android.content.Intent(this, AlarmService::class.java))
    }
}
