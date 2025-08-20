package app.alarmop.com.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.alarmop.com.presentation.ui.screens.AlarmListScreen
import app.alarmop.com.presentation.ui.screens.AlarmSetupScreen
import app.alarmop.com.presentation.ui.screens.RingingScreen

sealed class AlarmScreen(val route: String) {
    object AlarmList : AlarmScreen("alarm_list")
    object AlarmSetup : AlarmScreen("alarm_setup")
    object AlarmEdit : AlarmScreen("alarm_edit/{alarmId}")
    object AlarmRinging : AlarmScreen("alarm_ringing/{alarmId}")
    
    fun createRoute(vararg args: Any): String {
        var route = this.route
        args.forEach { arg ->
            route = route.replaceFirst("{.*?}".toRegex(), arg.toString())
        }
        return route
    }
}

@Composable
fun AlarmNavigation(
    navController: NavHostController = rememberNavController(),
    startDestination: String = AlarmScreen.AlarmList.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(AlarmScreen.AlarmList.route) {
            AlarmListScreen(
                onNavigateToAddAlarm = {
                    navController.navigate(AlarmScreen.AlarmSetup.route)
                },
                onNavigateToEditAlarm = { alarmId ->
                    navController.navigate(AlarmScreen.AlarmEdit.createRoute(alarmId))
                }
            )
        }
        
        composable(AlarmScreen.AlarmSetup.route) {
            AlarmSetupScreen(
                alarmId = null,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(AlarmScreen.AlarmEdit.route) { backStackEntry ->
            val alarmId = backStackEntry.arguments?.getString("alarmId")?.toLongOrNull()
            AlarmSetupScreen(
                alarmId = alarmId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(AlarmScreen.AlarmRinging.route) { backStackEntry ->
            val alarmId = backStackEntry.arguments?.getString("alarmId")?.toLongOrNull() ?: 0L
            RingingScreen(
                alarmId = alarmId,
                onDismissAlarm = {
                    navController.popBackStack(AlarmScreen.AlarmList.route, inclusive = false)
                }
            )
        }
    }
}
