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
fun PrivacyPolicyScreen(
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
                if(strings is com.example.mamacarebygroupce.data.AppStrings.Kinyarwanda) "Amabwiriza y'ibanga" else "Privacy Policy",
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
                "MamaCare+ Privacy Policy",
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

            PolicySection(
                title = "1. Information We Collect",
                content = "We collect information you provide directly to us, including your name, email address, phone number, and sensitive health data such as your Last Menstrual Period (LMP) and pregnancy symptoms."
            )

            PolicySection(
                title = "2. How We Use Your Data",
                content = "Your data is used to calculate your gestational age, provide personalized weekly tracking, and power our AI Risk Engine to identify potential health risks. We do not sell your personal data to third parties."
            )

            PolicySection(
                title = "3. AI Risk Detection",
                content = "Our AI tool is for informational purposes only. It uses your input to suggest risk levels (Low, Medium, High). It is NOT a substitute for professional medical advice."
            )

            PolicySection(
                title = "4. Data Security",
                content = "We use industry-standard encryption to protect your data. However, no method of transmission over the internet is 100% secure."
            )

            PolicySection(
                title = "5. Your Rights",
                content = "You can request to view, edit, or delete your personal and medical data at any time through the 'Account Info' section of the app."
            )

            Spacer(Modifier.height(40.dp))
            
            Text(
                "Contact us at privacy@mamacareplus.com if you have any questions.",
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
private fun PolicySection(title: String, content: String) {
    Column(modifier = Modifier.padding(bottom = 20.dp)) {
        Text(title, fontWeight = FontWeight.Bold, color = Color(0xFF003366), fontSize = 16.sp)
        Spacer(Modifier.height(8.dp))
        Text(content, fontSize = 14.sp, color = Color(0xFF666666), lineHeight = 20.sp)
    }
}
