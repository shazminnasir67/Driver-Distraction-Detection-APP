package com.example.app.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
fun PrivacyPolicyScreen(
    onBackClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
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
                    text = "Privacy Policy",
                    color = HeadingWhite,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                
                // Placeholder for alignment
                Box(modifier = Modifier.size(40.dp))
            }
            
            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 74.dp)
            ) {
                // Last Update
                Text(
                    text = "Last Update: 14/08/2024",
                    color = InstructionGray,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Privacy Policy Content
                Text(
                    text = "Privacy Policy",
                    color = HeadingWhite,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "At DrowsyGuard, we are committed to protecting your privacy and ensuring the security of your personal information. This Privacy Policy explains how we collect, use, and safeguard your data when you use our drowsiness detection application.",
                    color = InstructionGray,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Data Collection and Processing:\n\n• Camera Access: Our app requires camera access to analyze facial features for drowsiness detection. All video processing occurs locally on your device.\n\n• No Personal Data Storage: We do not store, record, or transmit any personal images, videos, or biometric data.\n\n• Anonymous Usage Statistics: We may collect anonymous, aggregated data about app performance and usage patterns to improve our services.\n\n• Device Information: We collect basic device information (model, OS version) to ensure compatibility and optimize performance.",
                    color = InstructionGray,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Data Security:\n\n• Local Processing: All drowsiness detection algorithms run entirely on your device, ensuring your privacy is maintained.\n\n• No Cloud Storage: Your facial data never leaves your device and is not stored in any cloud services.\n\n• Encryption: Any data transmission for app updates or anonymous statistics is encrypted using industry-standard protocols.\n\n• Regular Updates: We regularly update our security measures to protect against emerging threats.",
                    color = InstructionGray,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Terms & Conditions
                Text(
                    text = "Terms & Conditions",
                    color = PrimaryNeon,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "1. App Usage and Safety:\n\n• This app is designed as a safety aid and should not replace responsible driving practices, adequate rest, or professional medical advice.\n\n• Users must maintain full attention to the road and driving conditions at all times.\n\n• The app is not a substitute for proper sleep, and users should not drive when feeling drowsy regardless of app alerts.\n\n• We are not responsible for any accidents, injuries, or damages that may occur while using this application.",
                    color = InstructionGray,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "2. User Responsibilities and Limitations:\n\n• Users must grant necessary camera permissions for the app to function properly.\n\n• The app requires adequate lighting and proper phone positioning for accurate detection.\n\n• Users are responsible for keeping the app updated to the latest version for optimal performance.\n\n• We reserve the right to modify, suspend, or discontinue the app at any time without prior notice.\n\n• By using this app, you agree to these terms and acknowledge that you have read and understood our Privacy Policy.",
                    color = InstructionGray,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
