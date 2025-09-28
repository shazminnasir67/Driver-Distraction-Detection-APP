package com.example.app.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.app.R
import com.example.app.ui.theme.BackgroundDark
import com.example.app.ui.theme.HeadingWhite
import com.example.app.ui.theme.InstructionGray
import com.example.app.ui.theme.PrimaryNeon

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onCustomAlertsClick: () -> Unit,
    onAlertsHistoryClick: () -> Unit
) {
    var cameraAccess by remember { mutableStateOf(true) }
    var gpsAccess by remember { mutableStateOf(true) }
    var soundAlerts by remember { mutableStateOf(true) }
    var speedingAlerts by remember { mutableStateOf(true) }
    var stopSignAlerts by remember { mutableStateOf(true) }
    var unitsOfMeasure by remember { mutableStateOf("Mph") }
    var themeMode by remember { mutableStateOf("Day") }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back button
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2E2E2D))
                        .clickable { onBackClick() }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.back),
                        contentDescription = "Back",
                        modifier = Modifier.size(16.dp)
                    )
                }
                
                Text(
                    text = "Settings",
                    color = HeadingWhite,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                
                // Placeholder for alignment
                Box(modifier = Modifier.size(40.dp))
            }
            
            // Settings Sections
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Camera and permissions
                SettingsSection(
                    title = "Camera and permissions"
                ) {
                    SettingsToggleItem(
                        title = "Camera Access",
                        isChecked = cameraAccess,
                        onCheckedChange = { cameraAccess = it }
                    )
                    
                    SettingsToggleItem(
                        title = "GPS Access",
                        isChecked = gpsAccess,
                        onCheckedChange = { gpsAccess = it }
                    )
                }
                
                // Alerts and notifications
                SettingsSection(
                    title = "Alerts and notifications"
                ) {
                    SettingsToggleItem(
                        title = "Sound alerts",
                        isChecked = soundAlerts,
                        onCheckedChange = { soundAlerts = it }
                    )
                    
                    SettingsToggleItem(
                        title = "Speeding Alerts",
                        isChecked = speedingAlerts,
                        onCheckedChange = { speedingAlerts = it }
                    )
                    
                    SettingsToggleItem(
                        title = "Stop Sign alerts",
                        isChecked = stopSignAlerts,
                        onCheckedChange = { stopSignAlerts = it }
                    )
                }
                
                // User Interface
                SettingsSection(
                    title = "User Interface"
                ) {
                    SettingsValueItem(
                        title = "Units of measure",
                        value = unitsOfMeasure,
                        onClick = { /* Handle units selection */ }
                    )
                    
                    SettingsValueItem(
                        title = "Theme Mode",
                        value = themeMode,
                        onClick = { /* Handle theme selection */ }
                    )
                }
                
                // Customized Alerts
                SettingsSection(
                    title = "Customized Alerts"
                ) {
                    SettingsNavigationItem(
                        title = "Set up custom alerts",
                        onClick = onCustomAlertsClick
                    )
                    
                    SettingsNavigationItem(
                        title = "Alerts history",
                        onClick = onAlertsHistoryClick
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            color = HeadingWhite,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        
        content()
    }
}

@Composable
private fun SettingsToggleItem(
    title: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = HeadingWhite,
            style = MaterialTheme.typography.bodyLarge
        )
        
        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PrimaryNeon,
                checkedTrackColor = PrimaryNeon.copy(alpha = 0.3f),
                uncheckedThumbColor = Color(0xFF4A4A4A),
                uncheckedTrackColor = Color(0xFF2E2E2D)
            )
        )
    }
}

@Composable
private fun SettingsValueItem(
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = HeadingWhite,
            style = MaterialTheme.typography.bodyLarge
        )
        
        Text(
            text = value,
            color = HeadingWhite,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun SettingsNavigationItem(
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = HeadingWhite,
            style = MaterialTheme.typography.bodyLarge
        )
        
        Image(
            painter = painterResource(id = R.drawable.chevron_down),
            contentDescription = "Navigate",
            modifier = Modifier.size(16.dp)
        )
    }
}
