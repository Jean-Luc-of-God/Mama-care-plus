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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mamacarebygroupce.domain.models.User
import com.example.mamacarebygroupce.data.AppStrings

@Composable
fun SignUpStep1(
    user: User = User(), 
    strings: AppStrings,
    onBack: () -> Unit = {},
    onLoginClick: () -> Unit, 
    onCheckEmail: (String) -> Boolean,
    onContinue: (User) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    var fullName by remember { mutableStateOf(user.fullName) }
    var email by remember { mutableStateOf(user.email) }
    var phoneNumber by remember { mutableStateOf(user.phoneNumber) }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.back,
                        tint = colorScheme.primary
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text("MamaCare+", color = colorScheme.primary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                strings.login,
                color = colorScheme.secondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onLoginClick() }
            )
        }

        Spacer(Modifier.height(32.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 60.dp, height = 4.dp).background(colorScheme.primary, RoundedCornerShape(2.dp)))
            Spacer(Modifier.width(4.dp))
            Box(Modifier.size(width = 30.dp, height = 4.dp).background(colorScheme.outlineVariant, RoundedCornerShape(2.dp)))
            Spacer(Modifier.width(4.dp))
            Box(Modifier.size(width = 30.dp, height = 4.dp).background(colorScheme.outlineVariant, RoundedCornerShape(2.dp)))
            Spacer(Modifier.weight(1f))
            Text(strings.step1of3, color = colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = strings.beginSanctuary, 
            fontSize = 32.sp, 
            lineHeight = 40.sp,
            fontWeight = FontWeight.Bold, 
            color = colorScheme.onSurface
        )
        Text(
            text = strings.beginSanctuarySub,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp)
        )

        Spacer(Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surface)
        ) {
            Column(Modifier.padding(20.dp)) {
                InputField(strings.fullName, "Sarah Mitchell", fullName) { fullName = it; errorMessage = null }
                Spacer(Modifier.height(16.dp))
                InputField(strings.emailAddress, "sarah@example.com", email) { email = it; errorMessage = null }
                Spacer(Modifier.height(16.dp))
                InputField(strings.phoneNumber, "+250 780 000 000", phoneNumber) { phoneNumber = it; errorMessage = null }
                Spacer(Modifier.height(16.dp))
                InputField(strings.securePassword, "••••••••", password, isPassword = true) { password = it; errorMessage = null }
            }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp, start = 8.dp)
            )
        }

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = { 
                if (onCheckEmail(email)) {
                    onContinue(user.copy(fullName = fullName, email = email, phoneNumber = phoneNumber, password = password)) 
                } else {
                    errorMessage = strings.emailAlreadyRegistered
                }
            },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary)
        ) {
            Text(strings.createAccount + " →", fontSize = 16.sp, color = colorScheme.onPrimary)
        }
        
        Spacer(Modifier.height(16.dp))
        Text(
            strings.agreeTerms,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
            fontSize = 12.sp,
            color = colorScheme.onSurfaceVariant
        )
        
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun InputField(
    label: String, 
    placeholder: String, 
    value: String, 
    isPassword: Boolean = false, 
    onValueChange: (String) -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val colorScheme = MaterialTheme.colorScheme

    Column {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder) },
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = if (isPassword) {
                {
                    val image = if (passwordVisible)
                        Icons.Filled.Visibility
                    else Icons.Filled.VisibilityOff

                    val description = if (passwordVisible) 
                        (if(colorScheme.primary == Color(0xFF004AAD)) "Hide password" else "Hisha umubare w'ibanga") 
                    else 
                        (if(colorScheme.primary == Color(0xFF004AAD)) "Show password" else "Erekana umubare w'ibanga") 

                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = description)
                    }
                }
            } else null,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colorScheme.surfaceVariant,
                unfocusedContainerColor = colorScheme.surfaceVariant,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(16.dp)
        )
    }
}
