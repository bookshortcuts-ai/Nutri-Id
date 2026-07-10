package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.CanteenStaffDashboard
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ParentDashboard
import com.example.ui.screens.SchoolAdminDashboard
import com.example.ui.screens.StudentDashboard
import com.example.ui.theme.NutriIdTheme
import com.example.ui.viewmodel.NutriIdViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: NutriIdViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()

            NutriIdTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "login",
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("login") {
                        LoginScreen(
                            viewModel = viewModel,
                            onLoginSuccess = { role ->
                                val destination = when (role.uppercase()) {
                                    "STUDENT" -> "student"
                                    "PARENT" -> "parent"
                                    "STAFF" -> "staff"
                                    "ADMIN" -> "admin"
                                    else -> "login"
                                }
                                navController.navigate(destination) {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("student") {
                        StudentDashboard(
                            viewModel = viewModel,
                            onLogout = {
                                viewModel.logout()
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("parent") {
                        ParentDashboard(
                            viewModel = viewModel,
                            onLogout = {
                                viewModel.logout()
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("staff") {
                        CanteenStaffDashboard(
                            viewModel = viewModel,
                            onLogout = {
                                viewModel.logout()
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("admin") {
                        SchoolAdminDashboard(
                            viewModel = viewModel,
                            onLogout = {
                                viewModel.logout()
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
