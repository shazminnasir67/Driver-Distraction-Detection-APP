package com.example.app.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.app.R
import com.example.app.ui.theme.BackgroundDark
import com.example.app.ui.theme.HeadingWhite
import com.example.app.ui.theme.InstructionGray
import com.example.app.ui.theme.PrimaryNeon


@Composable
fun HelpCenterScreen(
    onBackClick: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("FAQ") }
    var selectedCategory by remember { mutableStateOf("Popular") }
    var expandedFAQ by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header with gradient background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = PrimaryNeon,
                        shape = RoundedCornerShape(
                            bottomStart = 40.dp,
                            bottomEnd = 40.dp,
                            topStart = 0.dp,
                            topEnd = 0.dp
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 32.dp)
            ) {
                Column {
                    // Top row with back button and title
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Back button
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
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
                            text = "Help Center",
                            color = Color.Black,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                        
                        // Placeholder for alignment
                        Box(modifier = Modifier.size(40.dp))
                    }
                    
                    Spacer(modifier = Modifier.height(26.dp))
                    
                    Text(
                        text = "How Can We Help You?",
                        color = Color(0xFF4A4A4A),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        placeholder = {
                            Text(
                                text = "Search...",
                                color = InstructionGray,
                                textAlign = TextAlign.Center
                            )
                        },
                        leadingIcon = {
                            Image(
                                painter = painterResource(id = R.drawable.search),
                                contentDescription = "Search",
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = HeadingWhite,
                            unfocusedTextColor = HeadingWhite,
                            cursorColor = PrimaryNeon,
                            focusedContainerColor = Color.Black,
                            unfocusedContainerColor = Color.Black
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        shape = RoundedCornerShape(55.dp),
                        singleLine = true,
                        textStyle = TextStyle(textAlign = TextAlign.Center)
                    )
                }
            }
            
            // Content Area
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 26.dp)
            ) {
                // Navigation Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TabButton(
                        text = "FAQ",
                        isSelected = selectedTab == "FAQ",
                        onClick = { selectedTab = "FAQ" },
                        modifier = Modifier.weight(1f)   //  give equal width
                    )

                    TabButton(
                        text = "Contact Us",
                        isSelected = selectedTab == "Contact Us",
                        onClick = { selectedTab = "Contact Us" },
                        modifier = Modifier.weight(1f)   //  give equal width
                    )
                }

                Spacer(modifier = Modifier.height(50.dp))
                
                if (selectedTab == "FAQ") {
                    // Category Filters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryButton(
                            text = "Popular",
                            isSelected = selectedCategory == "Popular",
                            onClick = { selectedCategory = "Popular" }
                        )
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        CategoryButton(
                            text = "General",
                            isSelected = selectedCategory == "General",
                            onClick = { selectedCategory = "General" }
                        )
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        CategoryButton(
                            text = "Services",
                            isSelected = selectedCategory == "Services",
                            onClick = { selectedCategory = "Services" }
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(40.dp))
                    
                    // FAQ Items
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val faqItems = when (selectedCategory) {
                            "Popular" -> listOf(
                                "How does the drowsiness detection work?" to "Our app uses advanced computer vision and machine learning to analyze facial features, eye movements, and head position in real-time to detect signs of drowsiness while driving.",
                                "What should I do when I get a drowsiness alert?" to "When you receive an alert, immediately pull over to a safe location, take a break, and rest. Never continue driving when drowsy as it's extremely dangerous.",
                                "How accurate is the drowsiness detection?" to "Our system has a 95%+ accuracy rate in detecting drowsiness signs. However, it's designed as a safety aid and should not replace good sleep habits and responsible driving.",
                                "Can I use this app while driving?" to "Yes, the app is designed to run in the background while driving. It continuously monitors for drowsiness signs and will alert you when needed without requiring interaction.",
                                "What if the app gives false alarms?" to "If you receive frequent false alarms, try adjusting the sensitivity settings in the app preferences or ensure good lighting conditions for better detection accuracy."
                            )
                            "General" -> listOf(
                                "How do I set up the app for the first time?" to "Download the app, grant camera permissions, position your phone so your face is clearly visible, and follow the setup wizard to calibrate the detection system.",
                                "What devices are supported?" to "The app works on Android devices with Android 8.0+ and a front-facing camera. For best results, use a device with good camera quality and processing power.",
                                "How much battery does the app use?" to "The app is optimized for efficiency and typically uses 5-10% battery per hour of driving. We recommend keeping your phone charged during long trips.",
                                "Can I use the app at night?" to "Yes, the app works in low-light conditions, but for best accuracy, ensure adequate lighting or use the phone's flashlight feature if needed.",
                                "Is my data private and secure?" to "Yes, all facial data is processed locally on your device and never stored or transmitted. We only collect anonymous usage statistics to improve the app."
                            )
                            "Services" -> listOf(
                                "How do I contact customer support?" to "You can reach our support team through the Contact Us section, email us at support@drowsydetection.com, or call our 24/7 helpline at 1-800-DROWSY.",
                                "Do you offer premium features?" to "Yes, our premium version includes advanced analytics, custom alert settings, trip history, and priority support. Upgrade through the app settings.",
                                "How do I report a bug or issue?" to "Use the 'Report Issue' feature in the app settings, or email us at bugs@drowsydetection.com with details about the problem you're experiencing.",
                                "Can I get a refund?" to "We offer a 30-day money-back guarantee. Contact support within 30 days of purchase for a full refund if you're not satisfied with the app.",
                                "Do you have a user manual?" to "Yes, you can access the complete user manual through the app settings or download it from our website at www.drowsydetection.com/manual."
                            )
                            else -> emptyList()
                        }
                        
                        faqItems.forEachIndexed { index, (question, answer) ->
                            FAQItem(
                                question = question,
                                answer = answer,
                                isExpanded = expandedFAQ == index,
                                onClick = { expandedFAQ = if (expandedFAQ == index) -1 else index }
                            )
                        }
                    }
                } else {
                    // Contact Us Options
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ContactOptionItem(
                            icon = R.drawable.personal, // Using placeholder icon
                            title = "Customer Service",
                            onClick = { /* Handle customer service - could open email or phone */ }
                        )
                        
                        ContactOptionItem(
                            icon = R.drawable.personal,
                            title = "Website",
                            onClick = { /* Handle website - could open browser */ }
                        )
                        
                        ContactOptionItem(
                            icon = R.drawable.personal,
                            title = "Whatsapp",
                            onClick = { /* Handle whatsapp - could open whatsapp */ }
                        )
                        
                        ContactOptionItem(
                            icon = R.drawable.personal,
                            title = "Facebook",
                            onClick = { /* Handle facebook - could open facebook */ }
                        )
                        
                        ContactOptionItem(
                            icon = R.drawable.personal,
                            title = "GitHub",
                            onClick = { /* Handle github - could open github */ }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        color = if (isSelected) PrimaryNeon else Color(0xFF4A4A4A),
        shape = RoundedCornerShape(25.dp)
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.Black else HeadingWhite,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .padding(vertical = 12.dp)
                .fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CategoryButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clickable { onClick() },
        color = if (isSelected) PrimaryNeon else Color(0xFF4A4A4A),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.Black else HeadingWhite,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun FAQItem(
    question: String,
    answer: String,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = Color(0xFF2E2E2D),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = question,
                    color = HeadingWhite,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                
                Image(
                    painter = painterResource(id = R.drawable.chevron_down),
                    contentDescription = "Expand",
                    modifier = Modifier.size(16.dp)
                )
            }
            
            if (isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = answer,
                    color = InstructionGray,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun ContactOptionItem(
    icon: Int,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(PrimaryNeon.copy(alpha = 0.2f))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = icon),
                contentDescription = title,
                modifier = Modifier.size(20.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        // Title
        Text(
            text = title,
            color = HeadingWhite,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        
        // Forward arrow
        Image(
            painter = painterResource(id = R.drawable.forward),
            contentDescription = "Navigate",
            modifier = Modifier.size(16.dp)
        )
    }
}
