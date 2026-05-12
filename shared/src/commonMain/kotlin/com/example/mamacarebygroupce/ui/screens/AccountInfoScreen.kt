package com.example.mamacarebygroupce.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mamacarebygroupce.domain.models.User

@Composable
fun AccountInfoScreen(
    user: User,
    strings: com.example.mamacarebygroupce.data.AppStrings = com.example.mamacarebygroupce.data.AppStrings.English,
    onBack: () -> Unit,
    onSave: (User) -> Unit
) {
    val primaryBlue = Color(0xFF004AAD)
    val textDark = Color(0xFF003366)

    var fullName by remember { mutableStateOf(user.fullName) }
    var email by remember { mutableStateOf(user.email) }
    var phoneNumber by remember { mutableStateOf(user.phoneNumber) }
    var location by remember { mutableStateOf(user.location) }
    var dueDate by remember { mutableStateOf(user.dueDate) }
    var bloodGroup by remember { mutableStateOf(user.bloodGroup) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                strings.personalDetails,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            EditableInfoItem(strings.fullName, fullName) { fullName = it }
            EditableInfoItem(strings.emailAddress, email) { email = it }
            EditableInfoItem(strings.phoneNumber, phoneNumber) { phoneNumber = it }
            EditableInfoItem(if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Aho uherereye" else "Location", location) { location = it }
            EditableInfoItem(strings.dueDate, dueDate) { dueDate = it }
            EditableInfoItem(if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Ubwoko bw'amaraso" else "Blood Group", bloodGroup) { bloodGroup = it }
            
            Spacer(Modifier.height(40.dp))
            
            Button(
                onClick = {
                    onSave(user.copy(
                        fullName = fullName,
                        email = email,
                        phoneNumber = phoneNumber,
                        location = location,
                        dueDate = dueDate,
                        bloodGroup = bloodGroup
                    ))
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Bika impinduka" else "Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
            }
            
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun EditableInfoItem(label: String, value: String, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF004AAD),
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )
    }
}
