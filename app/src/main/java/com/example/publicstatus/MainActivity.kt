package com.example.publicstatus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.publicstatus.ui.addstatus.AddStatusScreen
import com.example.publicstatus.ui.auth.AuthScreen
import com.example.publicstatus.ui.home.HomeScreen
import com.example.publicstatus.ui.mystatuses.MyStatusesScreen
import com.example.publicstatus.ui.theme.PublicStatusTheme
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            PublicStatusTheme {
                val navController = rememberNavController()
                val auth = Firebase.auth
                var startDestination by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(Unit) {
                    val user = auth.currentUser
                    startDestination = if (user != null && user.isEmailVerified) "home" else "auth"
                }

                if (startDestination != null) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = startDestination!!
                        ) {
                            composable("auth") {
                                AuthScreen(
                                    onAuthSuccess = {
                                        navController.navigate("home") {
                                            popUpTo("auth") { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable("home") {
                                HomeScreen(
                                    onAddStatus = { state, city ->
                                        navController.navigate("addStatus/$state/$city")
                                    },
                                    onViewMyStatuses = {
                                        navController.navigate("myStatuses")
                                    },
                                    onLogout = {
                                        auth.signOut()
                                        navController.navigate("auth") {
                                            popUpTo("home") { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable("myStatuses") {
                                MyStatusesScreen(
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(
                                route = "addStatus/{state}/{city}",
                                arguments = listOf(
                                    navArgument("state") { type = NavType.StringType },
                                    navArgument("city") { type = NavType.StringType }
                                )
                            ) { backStackEntry ->
                                val state = backStackEntry.arguments?.getString("state") ?: ""
                                val city = backStackEntry.arguments?.getString("city") ?: ""
                                AddStatusScreen(
                                    state = state,
                                    city = city,
                                    onBack = { navController.popBackStack() },
                                    onSuccess = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    PublicStatusTheme {
        AuthScreen()
    }
}
