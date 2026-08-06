@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.eduapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.room.Room
import com.example.eduapp.database.AppDatabase
import com.example.eduapp.screen.GameScreen
import com.example.eduapp.screen.LandingScreen
import com.example.eduapp.screen.ScoreScreen
import com.example.eduapp.screen.SettingScreen
import com.example.eduapp.screen.TestDBScreen
import com.example.eduapp.ui.theme.EduAppTheme
import com.example.eduapp.viewmodel.AppViewModel
import com.example.eduapp.viewmodel.AppViewModelFactory

/**
 * Main entry point of the Android application.
 * Responsibilities: Database initialization, ViewModel injection, and high-level Theme management.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val currentContext = applicationContext

        setContent {
            // Initialize Room database singleton
            val db = remember {
                Room.databaseBuilder(
                    currentContext.applicationContext,
                    AppDatabase::class.java,
                    "app_db",
                ).build()
            }
            
            // Inject AppViewModel using a custom factory to provide the database DAO
            val viewModel: AppViewModel = viewModel(
                factory = remember { AppViewModelFactory(db.appDao()) },
            )

            // Wrap the entire app in the custom theme, observing the ViewModel's dark mode state
            EduAppTheme(darkTheme = viewModel.isDarkMode) {
                AppNav(currentContext, viewModel)
                }
            }
        }
    }

/**
 * Main navigation controller for the application.
 * Defines all routes and handles data passing between screens.
 */
@Composable
fun AppNav(currentContext: Context, viewModel: AppViewModel) {
    val navController = rememberNavController()
    
    NavHost(navController = navController, startDestination = "landing") {
        // Welcome/Home screen
        composable("landing") { LandingScreen(navController, viewModel = viewModel) }
        
        // Settings/Configuration screen
        composable("setting") { SettingScreen(currentContext, navController, viewModel) }
        
        // Active gameplay screen with path-based arguments for name and difficulty level
        composable(
            route = "game/{userName}/{level}",
            arguments = listOf(
                navArgument("userName") { type = NavType.StringType },
                navArgument("level") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val userName = backStackEntry.arguments?.getString("userName") ?: "Player"
            val level = backStackEntry.arguments?.getString("level") ?: "1"
            GameScreen(currentContext, navController, viewModel, userName, level)
        }
        
        // Results/Leaderboard screen
        composable("score") { ScoreScreen(currentContext, navController, viewModel = viewModel) }
        
        // Debug screen for database verification
        composable("testDB") { TestDBScreen(currentContext) }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    EduAppTheme {
    }
}
