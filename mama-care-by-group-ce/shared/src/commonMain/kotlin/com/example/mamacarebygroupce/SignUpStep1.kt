package com.example.mamacarebygroupce

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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

@Composable
fun SignUpStep1(
    onLoginClick: () -> Unit, 
    onContinue: (String, String, String) -> Unit
) {
    val bgLight = Color(0xFFF8FBFF)
    val primaryBlue = Color(0xFF004AAD)

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgLight)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("MamaCare+", color = primaryBlue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                "Log In",
                color = Color(0xFF003366),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onLoginClick() }
            )
        }

        Spacer(Modifier.height(32.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 60.dp, height = 4.dp).background(primaryBlue, RoundedCornerShape(2.dp)))
            Spacer(Modifier.width(4.dp))
            Box(Modifier.size(width = 30.dp, height = 4.dp).background(Color(0xFFD1D1D1), RoundedCornerShape(2.dp)))
            Spacer(Modifier.width(4.dp))
            Box(Modifier.size(width = 30.dp, height = 4.dp).background(Color(0xFFD1D1D1), RoundedCornerShape(2.dp)))
            Spacer(Modifier.weight(1f))
            Text("STEP 1 OF 3", color = primaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(24.dp))
        Text("Begin Your\nSanctuary", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color(0xFF003366))
        Text(
            "Create your personal space for\nprenatal care and expert guidance.",
            fontSize = 16.sp,
            color = Color(0xFF666666),
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(4.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(20.dp)) {
                InputField("FULL NAME", "Sarah Mitchell", fullName) { fullName = it }
                Spacer(Modifier.height(16.dp))
                InputField("EMAIL ADDRESS", "sarah@example.com", email) { email = it }
                Spacer(Modifier.height(16.dp))
                InputField("SECURE PASSWORD", "••••••••", password, isPassword = true) { password = it }
            }
        }

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = { onContinue(fullName, email, password) },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
        ) {
            Text("Create Account →", fontSize = 16.sp)
        }
        
        Spacer(Modifier.height(16.dp))
        Text(
            "By signing up, you agree to our Privacy Policy\nand Terms of Service.",
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
            fontSize = 12.sp,
            color = Color(0xFF666666)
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

    Column {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF003366))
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

                    val description = if (passwordVisible) "Hide password" else "Show password"

                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = description)
                    }
                }
            } else null,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF0F4F8),
                unfocusedContainerColor = Color(0xFFF0F4F8),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(16.dp)
        )
    }
}
