package com.example.app.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app.R
import com.example.app.ui.theme.BackgroundDark
import com.example.app.ui.theme.HeadingWhite
import com.example.app.ui.theme.InstructionGray
import com.example.app.ui.theme.PrimaryNeon

@Composable
fun PersonalInfoScreen(
    onBackClick: () -> Unit,
    onUpdateProfile: () -> Unit
) {
    var fullName by remember { mutableStateOf("John Doe") }
    var phoneNumber by remember { mutableStateOf("+123 567 89000") }
    var email by remember { mutableStateOf("johndoe@example.com") }
    var dateOfBirth by remember { mutableStateOf("") }
    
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
                    text = "Profile",
                    color = HeadingWhite,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                
                // Settings button (placeholder)
                Box(
                    modifier = Modifier.size(40.dp)
                )
            }
            
            // Profile Picture and Info
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile Picture with Edit Button
                Box {
                    // Main profile picture
                    Image(
                        painter = painterResource(id = R.drawable.profile),
                        contentDescription = "Profile Picture",
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    
                    // Edit button overlay
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(PrimaryNeon)
                            .align(Alignment.BottomEnd)
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.pencil),
                            contentDescription = "Edit",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Shazmin Nasir",
                    color = HeadingWhite,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Last Login: Tuesday, 2025",
                    color = InstructionGray,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Form Fields
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Full Name
                Column {
                    Text(
                        text = "Full Name",
                        color = HeadingWhite,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryNeon,
                            unfocusedBorderColor = Color(0xFF4A4A4A),
                            focusedTextColor = HeadingWhite,
                            unfocusedTextColor = HeadingWhite,
                            cursorColor = PrimaryNeon
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                
                // Phone Number
                Column {
                    Text(
                        text = "Phone Number",
                        color = HeadingWhite,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryNeon,
                            unfocusedBorderColor = Color(0xFF4A4A4A),
                            focusedTextColor = HeadingWhite,
                            unfocusedTextColor = HeadingWhite,
                            cursorColor = PrimaryNeon
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                
                // Email
                Column {
                    Text(
                        text = "Email",
                        color = HeadingWhite,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryNeon,
                            unfocusedBorderColor = Color(0xFF4A4A4A),
                            focusedTextColor = HeadingWhite,
                            unfocusedTextColor = HeadingWhite,
                            cursorColor = PrimaryNeon
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                
                // Date of Birth
                Column {
                    Text(
                        text = "Date Of Birth",
                        color = HeadingWhite,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = dateOfBirth,
                        onValueChange = { dateOfBirth = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "DD / MM / YYYY",
                                color = InstructionGray
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryNeon,
                            unfocusedBorderColor = Color(0xFF4A4A4A),
                            focusedTextColor = HeadingWhite,
                            unfocusedTextColor = HeadingWhite,
                            cursorColor = PrimaryNeon
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Update Profile Button
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onUpdateProfile() },
                color = PrimaryNeon,
                shape = RoundedCornerShape(25.dp)
            ) {
                Text(
                    text = "Update Profile",
                    color = Color.Black,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
