package com.example.mamacarebygroupce

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import org.jetbrains.compose.ui.tooling.preview.Preview

enum class Screen {
    Welcome, Login, SignUp1, SignUp2, SignUp3, Home, Pregnancy, Settings, Account, AccountInfo, Chat, PrivacyPolicy, TermsOfService, Risk, Notifications, HelpCenter, Visits, Security, Admin
}

@Composable
fun MamaCareTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (useDarkTheme) {
        darkColorScheme()
    } else {
        lightColorScheme()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

@Composable
@Preview
fun App(
    onRiskDetected: (String) -> Unit = {},
    onVisitScheduled: (Int, Long, String, String) -> Unit = { _, _, _, _ -> },
    onWeeklyUpdate: (Int, Long) -> Unit = { _, _ -> }
) {
    // Single source of truth for the User data and theme
    val viewModel = remember { UserViewModel() }
    val user = viewModel.user
    val isDarkMode = viewModel.isDarkMode

    // Schedule weekly pregnancy update notification
    LaunchedEffect(user.pregnancyWeek) {
        val oneWeekFromNow = kotlinx.datetime.Clock.System.now().toEpochMilliseconds() + (7 * 24 * 60 * 60 * 1000L)
        onWeeklyUpdate(user.pregnancyWeek + 1, oneWeekFromNow)
    }
    
    var currentScreen by remember { mutableStateOf(Screen.Welcome) }

    MamaCareTheme(useDarkTheme = isDarkMode) {
        val showNavigation = currentScreen != Screen.Welcome && 
                             currentScreen != Screen.Login && 
                             currentScreen != Screen.SignUp1 &&
                             currentScreen != Screen.SignUp2 &&
                             currentScreen != Screen.SignUp3 &&
                             currentScreen != Screen.Admin

        Scaffold(
            bottomBar = {
                if (showNavigation) {
                    MamaNavbar(currentScreen) { selected ->
                        currentScreen = selected
                    }
                }
            }
        ) { padding ->
            Surface(
                modifier = Modifier.fillMaxSize().padding(padding),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (currentScreen) {
                        Screen.Welcome -> WelcomeScreen(
                            onStartJourney = { currentScreen = Screen.Login }
                        )
                        Screen.Login -> LoginScreen(
                            onLogin = { currentScreen = Screen.Home },
                            onCreateAccount = { currentScreen = Screen.SignUp1 }
                        )
                        Screen.SignUp1 -> SignUpStep1(
                            onLoginClick = { currentScreen = Screen.Login },
                            onContinue = { fullName, email, password -> 
                                currentScreen = Screen.SignUp2 
                            }
                        )
                        Screen.SignUp2 -> SignUpStep2(
                            onBack = { currentScreen = Screen.SignUp1 },
                            onContinue = { origin, residence -> 
                                currentScreen = Screen.SignUp3 
                            }
                        )
                        Screen.SignUp3 -> SignUpStep3(
                            onBack = { currentScreen = Screen.SignUp2 },
                            onFinish = { conditions, previous -> 
                                currentScreen = Screen.Home 
                            }
                        )
                        Screen.Home -> HomeScreen(
                            user = user,
                            onNavigateToRisk = { currentScreen = Screen.Risk },
                            onNavigateToVisits = { currentScreen = Screen.Visits }
                        )
                        Screen.Pregnancy -> PregnancyScreen(
                            user = user
                        )
                        Screen.Settings -> SettingsScreen(
                            onBack = { currentScreen = Screen.Account },
                            onLogout = { 
                                viewModel.logout {
                                    currentScreen = Screen.Welcome
                                }
                            },
                            onNavigateToPrivacy = { currentScreen = Screen.PrivacyPolicy },
                            onNavigateToTerms = { currentScreen = Screen.TermsOfService },
                            onNavigateToHelp = { currentScreen = Screen.HelpCenter },
                            onNavigateToNotifications = { currentScreen = Screen.Notifications },
                            isDarkMode = isDarkMode,
                            onToggleDarkMode = { viewModel.toggleDarkMode(it) }
                        )
                        Screen.Account -> AccountScreen(
                            user = user,
                            onNavigateToInfo = { currentScreen = Screen.AccountInfo },
                            onNavigateToSettings = { currentScreen = Screen.Settings },
                            onNavigateToNotifications = { currentScreen = Screen.Notifications },
                            onNavigateToHelp = { currentScreen = Screen.HelpCenter },
                            onNavigateToSecurity = { currentScreen = Screen.Security },
                            onLogout = { 
                                viewModel.logout {
                                    currentScreen = Screen.Welcome
                                }
                            }
                        )
                        Screen.AccountInfo -> AccountInfoScreen(
                            user = user,
                            onBack = { currentScreen = Screen.Account },
                            onSave = { updatedUser ->
                                viewModel.updateUser(updatedUser)
                                currentScreen = Screen.Account
                            }
                        )
                        Screen.Chat -> ChatScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = Screen.Home }
                        )
                        Screen.PrivacyPolicy -> PrivacyPolicyScreen(
                            onBack = { currentScreen = Screen.Settings }
                        )
                        Screen.TermsOfService -> TermsOfServiceScreen(
                            onBack = { currentScreen = Screen.Settings }
                        )
                        Screen.Risk -> RiskScreen(
                            user = user,
                            onBack = { currentScreen = Screen.Home },
                            onRiskDetected = onRiskDetected
                        )
                        Screen.Notifications -> NotificationsScreen(
                            onBack = { currentScreen = Screen.Account }
                        )
                        Screen.HelpCenter -> HelpCenterScreen(
                            onBack = { currentScreen = Screen.Account }
                        )
                        Screen.Visits -> VisitsScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = Screen.Home },
                            onFullTranscribe = { _, _ ->
                                currentScreen = Screen.Chat
                            },
                            onVisitScheduled = onVisitScheduled
                        )
                        Screen.Security -> SecurityScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = Screen.Account }
                        )
                        Screen.Admin -> AdminScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = Screen.Home }
                        )
                        Screen.Security -> SecurityScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = Screen.Account }
                        )
                        Screen.Admin -> AdminScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = Screen.Home }
                        )
                    }

                    // Hidden Admin Access - Long press the AI button to enter Admin mode
                    if (showNavigation && currentScreen != Screen.Chat) {
                        DraggableAIButton(
                            onClick = { currentScreen = Screen.Chat },
                            onLongClick = { currentScreen = Screen.Admin }
                        )
                    }
                }
            }
        }
    }
}
