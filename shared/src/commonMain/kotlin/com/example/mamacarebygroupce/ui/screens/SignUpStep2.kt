package com.example.mamacarebygroupce.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.mamacarebygroupce.domain.models.User
import com.example.mamacarebygroupce.data.AppStrings
import com.example.mamacarebygroupce.location.LocationProvider

@Composable
fun SignUpStep2(
    user: User = User(),
    strings: AppStrings,
    locationProvider: LocationProvider? = null,
    onBack: () -> Unit,
    onContinue: (User) -> Unit
) {
    val bgLight = Color(0xFFF8FBFF)
    val primaryBlue = Color(0xFF004AAD)
    val primaryCyan = Color(0xFF00D2C1)

    var countryOfOrigin by remember { mutableStateOf(user.countryOfOrigin.ifBlank { "Unknown" }) }
    var countryOfResidence by remember { mutableStateOf(user.countryOfResidence.ifBlank { "Unknown" }) }

    // Location permission dialog state
    var showLocationPermissionDialog by remember { mutableStateOf(false) }
    var isDetectingLocation by remember { mutableStateOf(false) }

    // Show permission dialog if residence is still "Unknown" when the screen first loads
    LaunchedEffect(Unit) {
        if (countryOfResidence == "Unknown" || countryOfResidence.isBlank()) {
            showLocationPermissionDialog = true
        }
    }

    // Permission dialog — asks user before accessing GPS
    if (showLocationPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showLocationPermissionDialog = false },
            icon = { Icon(Icons.Default.LocationOn, null, tint = primaryBlue) },
            title = { Text(strings.locationPermissionTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.locationPermissionBody, fontSize = 14.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        showLocationPermissionDialog = false
                        isDetectingLocation = true
                        locationProvider?.getCurrentCountry { detectedCountry ->
                            isDetectingLocation = false
                            if (!detectedCountry.isNullOrBlank()) {
                                countryOfResidence = detectedCountry
                            }
                        } ?: run { isDetectingLocation = false }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                ) {
                    Text(if(strings is AppStrings.Kinyarwanda) "Emeza" else "Allow", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocationPermissionDialog = false }) {
                    Text(if(strings is AppStrings.Kinyarwanda) "Reka" else "Skip", color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgLight)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        // Step Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.step2of3,
                color = primaryCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Row {
                Box(Modifier.size(width = 40.dp, height = 4.dp).background(Color(0xFFD1D1D1), RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(4.dp))
                Box(Modifier.size(width = 40.dp, height = 4.dp).background(primaryCyan, RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(4.dp))
                Box(Modifier.size(width = 40.dp, height = 4.dp).background(Color(0xFFD1D1D1), RoundedCornerShape(2.dp)))
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(strings.regionalSetup, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF003366))
        Text(
            strings.regionalSetupSub,
            fontSize = 14.sp,
            color = Color(0xFF666666),
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(20.dp)) {
                SearchableCountryDropdown(strings.countryOfOrigin, countryOfOrigin) { countryOfOrigin = it }
                Spacer(Modifier.height(24.dp))

                // Country of Residence with "Use current location" option
                SearchableCountryDropdown(strings.countryOfResidence, countryOfResidence) { countryOfResidence = it }

                Spacer(Modifier.height(12.dp))

                // "Use current location" button — only shown when residence is still unknown/blank
                if (isDetectingLocation) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = primaryBlue
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            strings.detectingLocation,
                            fontSize = 13.sp,
                            color = primaryBlue
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            showLocationPermissionDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryBlue)
                    ) {
                        Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.useCurrentLocation, fontSize = 14.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(48.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = onBack,
                modifier = Modifier.weight(0.4f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(strings.back, color = MaterialTheme.colorScheme.onSurface)
            }
            Button(
                onClick = { 
                    onContinue(user.copy(
                        countryOfOrigin = countryOfOrigin, 
                        countryOfResidence = countryOfResidence,
                        location = countryOfResidence // Sync location with residence as requested
                    )) 
                },
                modifier = Modifier.weight(0.6f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(strings.continueText + " →", color = MaterialTheme.colorScheme.onPrimary)
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun SearchableCountryDropdown(label: String, selected: String, onSelect: (String) -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    
    Column {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF003366))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .background(Color(0xFFF0F4F8), RoundedCornerShape(16.dp))
                .clickable { showDialog = true }
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(selected, modifier = Modifier.weight(1f))
                Icon(Icons.Default.ArrowDropDown, null)
            }
        }
    }

    if (showDialog) {
        CountrySelectionDialog(
            onDismiss = { showDialog = false },
            onSelect = {
                onSelect(it)
                showDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountrySelectionDialog(onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    val countries = listOf(
        "Afghanistan", "Algeria", "Angola", "Argentina", "Australia", "Austria", "Bangladesh",
        "Belgium", "Brazil", "Cameroon", "Canada", "China", "Côte d'Ivoire", "Denmark",
        "Egypt", "Ethiopia", "Finland", "France", "Germany", "Ghana", "India", "Indonesia",
        "Italy", "Japan", "Kenya", "Malaysia", "Mexico", "Netherlands", "Nigeria", "Norway",
        "Pakistan", "Philippines", "Poland", "Portugal", "Rwanda", "Senegal", "Singapore",
        "South Africa", "South Korea", "Spain", "Sweden", "Switzerland", "Tanzania",
        "Uganda", "United Kingdom", "United States", "Unknown"
    )
    val filteredCountries = countries.filter { it.contains(searchQuery, ignoreCase = true) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Select Country", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, null)
                    }
                }
                
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search country...") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(filteredCountries) { country ->
                        Text(
                            text = country,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(country) }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            fontSize = 16.sp
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
                    }
                }
            }
        }
    }
}
