package org.delcom.scorelog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import org.delcom.scorelog.data.preferences.UserPreferences
import org.delcom.scorelog.ui.AppNavigation
import org.delcom.scorelog.ui.Screen
import org.delcom.scorelog.ui.theme.ScoreLogTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var prefs: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ScoreLogTheme {
                val navController = rememberNavController()
                val startDestination = if (prefs.isLoggedIn()) {
                    Screen.MatchList.route
                } else {
                    Screen.Login.route
                }
                AppNavigation(
                    navController = navController,
                    startDestination = startDestination
                )
            }
        }
    }
}