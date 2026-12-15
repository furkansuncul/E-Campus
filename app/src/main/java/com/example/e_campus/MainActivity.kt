package com.example.e_campus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.e_campus.ui.theme.ECampusTheme

enum class Screen {
    Welcome,
    SignIn,
    SignUp,
    Home
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ECampusTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ECampusApp(
                        modifier = Modifier
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ECampusApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val userManager = remember { UserManager(context) }

    var currentScreen by remember { mutableStateOf(Screen.Welcome) }
    var loggedInUserName by remember {
        mutableStateOf(userManager.getActiveUser()?.fullName ?: userManager.getSavedUser()?.fullName ?: "")
    }
    var activeAccountKey by remember {
        mutableStateOf(userManager.getActiveAccountKey())
    }

    when (currentScreen) {
        Screen.Welcome -> {
            WelcomeScreen(
                onNavigateToSignIn = { currentScreen = Screen.SignIn },
                onNavigateToSignUp = { currentScreen = Screen.SignUp },
                modifier = modifier
            )
        }
        Screen.SignIn -> {
            LoginScreen(
                onNavigateBack = { currentScreen = Screen.Welcome },
                onNavigateToSignUp = { currentScreen = Screen.SignUp },
                onLoginSuccess = { name ->
                    loggedInUserName = name
                    activeAccountKey = userManager.getActiveAccountKey()
                    currentScreen = Screen.Home
                },
                modifier = modifier
            )
        }
        Screen.SignUp -> {
            SignUpScreen(
                onNavigateBack = { currentScreen = Screen.Welcome },
                onNavigateToSignIn = { currentScreen = Screen.SignIn },
                onSignUpSuccess = {
                    loggedInUserName = userManager.getSavedUser()?.fullName ?: ""
                    currentScreen = Screen.SignIn
                },
                modifier = modifier
            )
        }
        Screen.Home -> {
            key(activeAccountKey) {
                HomeScreen(
                    userName = loggedInUserName,
                    onLogout = {
                        userManager.logout()
                        activeAccountKey = ""
                        currentScreen = Screen.Welcome
                    },
                    modifier = modifier
                )
            }
        }
    }
}
