package com.example.mamacarebygroupce.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import org.jetbrains.compose.ui.tooling.preview.Preview
import com.example.mamacarebygroupce.domain.models.User
import com.example.mamacarebygroupce.data.UserViewModel
import com.example.mamacarebygroupce.ui.components.*
import com.example.mamacarebygroupce.VoiceRecorderScreen

enum class Screen {
    Welcome, Login, SignUp1, SignUp2, SignUp3, Home, Pregnancy, Settings, Account, AccountInfo, Security, Chat, PrivacyPolicy, TermsOfService, Risk, Notifications, HelpCenter, Visits, VoiceRecorder
}

val PrimaryBlue = Color(0xFF004AAD)
val SecondaryGreen = Color(0xFF00875A)
val BackgroundLight = Color(0xFFF8FBFF)

@Composable
fun MamaCareTheme(
    useDarkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (useDarkTheme) {
        darkColorScheme(
            primary = Color(0xFFD0E4FF),
            secondary = Color(0xFFB4F1CF),
            surface = Color(0xFF1A1C1E),
            background = Color(0xFF111315),
            outline = Color(0xFF8E9199),
            outlineVariant = Color(0xFF44474E)
        )
    } else {
        lightColorScheme(
            primary = PrimaryBlue,
            onPrimary = Color.White,
            secondary = SecondaryGreen,
            onSecondary = Color.White,
            surface = Color.White,
            background = BackgroundLight,
            primaryContainer = Color(0xFFD0E4FF),
            secondaryContainer = Color(0xFFE0F7F1),
            outline = Color(0xFF74777F),
            outlineVariant = Color(0xFFC4C6D0)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}

@Composable
@Preview
fun App(
    driverFactory: com.example.mamacarebygroupce.db.DatabaseDriverFactory? = null,
    locationProvider: com.example.mamacarebygroupce.location.LocationProvider? = null,
    notificationService: com.example.mamacarebygroupce.notifications.NotificationService? = null,
    geminiApiKey: String = "",
    speechApiKey: String = ""
) {
    val viewModel = remember {
        val repository = driverFactory?.let { com.example.mamacarebygroupce.data.MamaRepository(it) }
        UserViewModel(repository, notificationService, locationProvider)
    }

    // Use GEMINI API key as a fallback for speech if SPEECH_API_KEY is not provided.
    val effectiveSpeechKey = remember(geminiApiKey, speechApiKey) {
        if (speechApiKey.isBlank()) geminiApiKey else speechApiKey
    }

    // Update API Key if it changes (proactive update)
    LaunchedEffect(geminiApiKey) {
        // ViewModel could have a setter for API key if needed, 
        // but for now it's passed directly to screens.
    }

    var currentScreen by remember { mutableStateOf(Screen.Welcome) }
    var draftUser by remember { mutableStateOf(User()) }
    var pendingVoiceReport by remember { mutableStateOf<String?>(null) }

    MamaCareTheme(useDarkTheme = viewModel.isDarkMode) {
        val showNavigation = currentScreen != Screen.Welcome &&
                currentScreen != Screen.Login &&
                currentScreen != Screen.SignUp1 &&
                currentScreen != Screen.SignUp2 &&
                currentScreen != Screen.SignUp3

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
                            strings = viewModel.strings,
                            onToggleLanguage = { viewModel.toggleLanguage() },
                            onStartJourney = { currentScreen = Screen.Login }
                        )
                        Screen.Login -> LoginScreen(
                            viewModel = viewModel,
                            strings = viewModel.strings,
                            onBack = { currentScreen = Screen.Welcome },
                            onLoginSuccess = { currentScreen = Screen.Home },
                            onCreateAccount = { currentScreen = Screen.SignUp1 }
                        )
                        Screen.SignUp1 -> SignUpStep1(
                            user = draftUser,
                            strings = viewModel.strings,
                            onBack = { currentScreen = Screen.Login },
                            onLoginClick = { currentScreen = Screen.Login },
                            onCheckEmail = { email -> viewModel.isEmailAvailable(email) },
                            onContinue = { updatedUser ->
                                draftUser = updatedUser
                                currentScreen = Screen.SignUp2
                            }
                        )
                        Screen.SignUp2 -> SignUpStep2(
                            user = draftUser,
                            strings = viewModel.strings,
                            onBack = { currentScreen = Screen.SignUp1 },
                            onContinue = { updatedUser ->
                                draftUser = updatedUser
                                currentScreen = Screen.SignUp3
                            }
                        )
                        Screen.SignUp3 -> SignUpStep3(
                            user = draftUser,
                            strings = viewModel.strings,
                            onBack = { currentScreen = Screen.SignUp2 },
                            onFinish = { newUser ->
                                viewModel.updateUser(newUser)
                                viewModel.syncWithFhir()
                                currentScreen = Screen.Home
                            }
                        )
                        Screen.Home -> HomeScreen(
                            user = viewModel.user,
                            strings = viewModel.strings,
                            onNavigateToRisk = { currentScreen = Screen.Risk },
                            onNavigateToVisits = { currentScreen = Screen.Visits },
                            onNavigateToVoiceRecorder = { currentScreen = Screen.VoiceRecorder }
                        )
                        Screen.Pregnancy -> PregnancyScreen(
                            user = viewModel.user,
                            strings = viewModel.strings
                        )
                        Screen.Settings -> SettingsScreen(
                            strings = viewModel.strings,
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
                            isDarkMode = viewModel.isDarkMode,
                            onToggleDarkMode = { viewModel.toggleDarkMode(it) }
                        )
                        Screen.Account -> AccountScreen(
                            user = viewModel.user,
                            strings = viewModel.strings,
                            onNavigateToInfo = { currentScreen = Screen.AccountInfo },
                            onNavigateToSecurity = { currentScreen = Screen.Security },
                            onNavigateToSettings = { currentScreen = Screen.Settings },
                            onNavigateToNotifications = { currentScreen = Screen.Notifications },
                            onNavigateToHelp = { currentScreen = Screen.HelpCenter },
                            onLogout = {
                                viewModel.logout {
                                    currentScreen = Screen.Welcome
                                }
                            }
                        )
                        Screen.AccountInfo -> AccountInfoScreen(
                            user = viewModel.user,
                            strings = viewModel.strings,
                            onBack = { currentScreen = Screen.Account },
                            onSave = { updatedUser ->
                                viewModel.updateUser(updatedUser)
                                viewModel.syncWithFhir()
                                currentScreen = Screen.Account
                            }
                        )
                        Screen.Security -> SecurityScreen(
                            strings = viewModel.strings,
                            onBack = { currentScreen = Screen.Account },
                            onOpenTerms = { currentScreen = Screen.TermsOfService },
                            onOpenPrivacy = { currentScreen = Screen.PrivacyPolicy }
                        )
                        Screen.Chat -> ChatScreen(
                            user = viewModel.user,
                            strings = viewModel.strings,
                            onBack = { 
                                pendingVoiceReport = null
                                currentScreen = Screen.Home 
                            },
                            geminiApiKey = geminiApiKey,
                            viewModel = viewModel,
                            initialMessage = pendingVoiceReport
                        )
                        Screen.PrivacyPolicy -> PrivacyPolicyScreen(
                            strings = viewModel.strings,
                            onBack = { currentScreen = Screen.Settings }
                        )
                        Screen.TermsOfService -> TermsOfServiceScreen(
                            strings = viewModel.strings,
                            onBack = { currentScreen = Screen.Settings }
                        )
                        Screen.Risk -> RiskScreen(
                            user = viewModel.user,
                            strings = viewModel.strings,
                            onBack = { currentScreen = Screen.Home },
                            onRiskLevelSelected = { risk ->
                                viewModel.updateRiskLevel(
                                    risk = risk.label(viewModel.strings),
                                    isHigh = (risk == RiskLevel.HIGH)
                                )
                            }
                        )
                        Screen.Notifications -> NotificationsScreen(
                            strings = viewModel.strings,
                            onBack = { currentScreen = Screen.Account }
                        )
                        Screen.HelpCenter -> HelpCenterScreen(
                            strings = viewModel.strings,
                            onBack = { currentScreen = Screen.Account }
                        )
                        Screen.Visits -> VisitsScreen(
                            viewModel = viewModel,
                            strings = viewModel.strings,
                            onBack = { currentScreen = Screen.Home },
                            onFullTranscribe = { _, text ->
                                pendingVoiceReport = text
                                currentScreen = Screen.Chat
                            },
                            speechApiKey = effectiveSpeechKey
                        )
                        Screen.VoiceRecorder -> VoiceRecorderScreen(
                            strings = viewModel.strings,
                            onBack = { currentScreen = Screen.Home },
                            onSendToChat = { report ->
                                pendingVoiceReport = report
                                currentScreen = Screen.Chat
                            },
                            speechApiKey = effectiveSpeechKey
                        )
                    }

                    if (showNavigation && currentScreen != Screen.Chat) {
                        DraggableAIButton(onClick = { currentScreen = Screen.Chat })
                    }
                }
            }
        }
    }
}
