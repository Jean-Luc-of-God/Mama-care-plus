package com.example.mamacarebygroupce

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

@Composable
fun SignUpStep2(onBack: () -> Unit, onContinue: (String, String) -> Unit) {
    val bgLight = Color(0xFFF8FBFF)
    val primaryBlue = Color(0xFF004AAD)
    val primaryCyan = Color(0xFF00D2C1)
    
    var countryOfOrigin by remember { mutableStateOf("Nigeria") }
    var countryOfResidence by remember { mutableStateOf("Nigeria") }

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
                text = "STEP 2 OF 3",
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
        Text("Regional Setup", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF003366))
        Text(
            "Setting your residence helps us provide the correct emergency medical lines and find hospitals near you.",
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
                SearchableCountryDropdown("COUNTRY OF ORIGIN", countryOfOrigin) { countryOfOrigin = it }
                Spacer(Modifier.height(24.dp))
                SearchableCountryDropdown("COUNTRY OF RESIDENCE", countryOfResidence) { countryOfResidence = it }
            }
        }

        Spacer(Modifier.height(48.dp))
        
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = onBack,
                modifier = Modifier.weight(0.4f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("Back", color = Color.Black)
            }
            Button(
                onClick = { onContinue(countryOfOrigin, countryOfResidence) },
                modifier = Modifier.weight(0.6f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("Continue →", color = Color.White)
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
    val filteredCountries = CountryProvider.countries.filter { 
        it.name.contains(searchQuery, ignoreCase = true) 
    }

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
                            text = country.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(country.name) }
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
