package com.example.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// 🎨 Custom Dark Color Scheme
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryNeon,        // Neon Lime
    onPrimary = HeadingBlack,     // Text on neon buttons
    secondary = InstructionGray,  // Subtext / instructions
    onSecondary = HeadingWhite,
    background = BackgroundDark,  // Main background
    onBackground = HeadingWhite,  // Default text on background
    surface = BackgroundDark,     // Cards, surfaces
    onSurface = ParagraphGray,    // Body text
    error = DisabledGray,         // Disabled / error
    onError = HeadingWhite
)

@Composable
fun APPTheme(
    darkTheme: Boolean = true, // Force dark theme
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
