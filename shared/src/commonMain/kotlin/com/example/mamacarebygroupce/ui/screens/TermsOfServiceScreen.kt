package com.example.mamacarebygroupce.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TermsOfServiceScreen(
    strings: com.example.mamacarebygroupce.data.AppStrings = com.example.mamacarebygroupce.data.AppStrings.English,
    onBack: () -> Unit
) {
    val bgLight = Color(0xFFF8FBFF)
    val textDark = Color(0xFF003366)
    val primaryBlue = Color(0xFF004AAD)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgLight)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.Gray)
            }
            Text(
                if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Amategeko na Serivisi" else "Terms of Service",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = textDark,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                "MamaCare+ Terms of Service",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = primaryBlue
            )
            Text(
                "Last updated: October 2024",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            TermSection(
                title = "1. Acceptance of Terms",
                content = "By downloading and using MamaCare+, you agree to be bound by these Terms of Service. If you do not agree to these terms, please do not use the application."
            )

            TermSection(
                title = "2. No Medical Advice",
                content = "MamaCare+ provides health-related information and an AI Risk Engine for educational and tracking purposes ONLY. This application is NOT a medical device and does NOT provide professional medical advice, diagnosis, or treatment. Always seek the advice of your physician or other qualified health provider with any questions you may have regarding a medical condition."
            )

            TermSection(
                title = "3. Emergency Situations",
                content = "In the event of a medical emergency, do NOT rely on MamaCare+. Immediately call your local emergency services or go to the nearest hospital."
            )

            TermSection(
                title = "4. User Accounts",
                content = "You are responsible for maintaining the confidentiality of your account credentials and for all activities that occur under your account."
            )

            TermSection(
                title = "5. Data Use",
                content = "Usage of MamaCare+ involves the collection and processing of personal and health data. Please refer to our Privacy Policy for more details."
            )

            TermSection(
                title = "6. Limitation of Liability",
                content = "MamaCare+ and its developers are not liable for any health complications, missed appointments, or incorrect triage results. The app is a companion tool, not a medical professional."
            )

            Spacer(Modifier.height(40.dp))
            
            Text(
                "If you have any questions regarding these terms, contact legal@mamacareplus.com.",
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun TermSection(title: String, content: String) {
    Column(modifier = Modifier.padding(bottom = 20.dp)) {
        Text(title, fontWeight = FontWeight.Bold, color = Color(0xFF003366), fontSize = 16.sp)
        Spacer(Modifier.height(8.dp))
        Text(content, fontSize = 14.sp, color = Color(0xFF666666), lineHeight = 20.sp)
    }
}
