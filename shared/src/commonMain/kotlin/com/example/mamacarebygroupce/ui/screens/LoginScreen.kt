package com.example.mamacarebygroupce.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mamacarebygroupce.domain.models.User
import com.example.mamacarebygroupce.data.UserViewModel
import com.example.mamacarebygroupce.data.AppStrings

@Composable
fun LoginScreen(
    viewModel: UserViewModel, 
    strings: AppStrings,
    onBack: () -> Unit = {},
    onLoginSuccess: () -> Unit, 
    onCreateAccount: () -> Unit
) {
    val bgLight = Color(0xFFF8FBFF)
    val primaryBlue = Color(0xFF004AAD)

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgLight)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.back,
                    tint = primaryBlue
                )
            }
        }
        
        Spacer(Modifier.height(16.dp))
        Text("MamaCare+", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = primaryBlue)
        Text(strings.welcomeSanctuary, fontSize = 14.sp, color = Color(0xFF666666))

        Spacer(Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(4.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(24.dp)) {
                if (errorMessage != null) {
                    Text(errorMessage!!, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                }

                Text(strings.emailOrPhone, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF003366))
                TextField(
                    value = email,
                    onValueChange = { 
                        email = it 
                        errorMessage = null
                    },
                    placeholder = { Text("hello@example.com") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF0F4F8),
                        unfocusedContainerColor = Color(0xFFF0F4F8),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(Modifier.height(20.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.password, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF003366))
                    Text(strings.forgotPassword, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = primaryBlue)
                }

                TextField(
                    value = password,
                    onValueChange = { 
                        password = it 
                        errorMessage = null
                    },
                    placeholder = { Text("••••••••") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = null)
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF0F4F8),
                        unfocusedContainerColor = Color(0xFFF0F4F8),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = { 
                        if (email.isBlank() || password.isBlank()) {
                            errorMessage = if (strings is AppStrings.Kinyarwanda) "Uzuza imeyeli n'umubare w'ibanga" else "Please enter both email and password"
                        } else {
                            viewModel.login(email, password) { success ->
                                if (success) {
                                    onLoginSuccess()
                                } else {
                                    errorMessage = if (strings is AppStrings.Kinyarwanda) "Imeyeli cyangwa umubare w'ibanga si byo" else "Invalid email or password"
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                ) {
                    Text(strings.login, fontSize = 16.sp)
                }

                Spacer(Modifier.height(24.dp))
                Text(
                    strings.orContinueWith,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontSize = 10.sp,
                    color = Color(0xFF999999)
                )

                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedButton(
                        onClick = { onLoginSuccess() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.google, color = Color.Black)
                    }
                    OutlinedButton(
                        onClick = { onLoginSuccess() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.apple, color = Color.Black)
                    }
                }
            }
        }

        Spacer(Modifier.height(32.dp))

        Row {
            Text(strings.dontHaveAccount, color = Color(0xFF666666))
            Text(
                strings.createAccount,
                color = primaryBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onCreateAccount() }
            )
        }
        Spacer(Modifier.height(32.dp))
    }
}
