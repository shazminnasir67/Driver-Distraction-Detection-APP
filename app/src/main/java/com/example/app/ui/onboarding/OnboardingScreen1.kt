package com.example.app.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.app.R
import com.example.app.ui.theme.DisabledGray

@Composable
fun OnboardingScreen1(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        // Skip button
        TextButton(
            onClick = onSkip,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Text(
                text = "Skip",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        }

        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 30.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top section - Center aligned
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(0.dp))

                // Illustration
                Image(
                    painter = painterResource(id = R.drawable.onboarding_1),
                    contentDescription = "Onboarding Illustration 1",
                    modifier = Modifier
                        .size(470.dp),
                    contentScale = ContentScale.Fit
                )
            }

            // Middle section - Left aligned
            Column(
                modifier = Modifier.offset(y = (-40).dp)
            ){
                Spacer(modifier = Modifier.height(0.dp))

                // Text content
                Text(
                    text = "Your AI Co-Pilot\non Every Trip",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Get actionable insights and analytics\nfor safer, smarter driving.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Bottom section - Center aligned
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
//                Spacer(modifier = Modifier.weight(0.3f))

                // Next button
                Button(
                    onClick = onNext,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.Black,
                        disabledContainerColor = DisabledGray,
                        disabledContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Text(
                        text = "Next",
                        style = MaterialTheme.typography.titleSmall
                    )
                }

            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Page indicator
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(4.dp)
                    .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
            )
            Box(
                modifier = Modifier
                    .width(32.dp)
                    .height(4.dp)
                    .background(MaterialTheme.colorScheme.onBackground, RoundedCornerShape(2.dp))
            )
        }
    }
}
