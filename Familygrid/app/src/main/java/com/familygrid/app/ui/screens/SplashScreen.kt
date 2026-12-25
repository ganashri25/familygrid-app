package com.familygrid.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.familygrid.app.ui.components.FamilygridLogo
import com.familygrid.app.ui.theme.CreamWhite
import com.familygrid.app.ui.theme.FamilygridTheme
import com.familygrid.app.ui.theme.PlumMuted
import com.familygrid.app.ui.theme.RoyalPlum
import com.familygrid.app.ui.theme.SoftLavender
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Splash screen featuring the Familygrid logo, app name, and tagline
 * "Save family clothing sizes by brand." on a Cream White background with
 * Royal Plum and Soft Lavender decorative accents.
 *
 * After a short entrance animation it routes to either Login or Dashboard
 * based on [isAuthenticated].
 */
@Composable
fun SplashScreen(
    isAuthenticated: Boolean,
    onNavigateToLogin: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val logoScale = remember { Animatable(0.75f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
        }
        launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
            )
        }
        delay(250)
        textAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
        )
        delay(1200)
        if (isAuthenticated) {
            onNavigateToDashboard()
        } else {
            onNavigateToLogin()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CreamWhite)
    ) {
        // Decorative Soft Lavender blob (top-right)
        Box(
            modifier = Modifier
                .size(220.dp)
                .align(Alignment.TopEnd)
                .offset(x = 72.dp, y = (-64).dp)
                .clip(CircleShape)
                .background(SoftLavender.copy(alpha = 0.28f))
        )

        // Decorative Royal Plum ring (top-right inner accent)
        Box(
            modifier = Modifier
                .size(110.dp)
                .align(Alignment.TopEnd)
                .offset(x = 24.dp, y = 44.dp)
                .border(
                    width = 2.dp,
                    color = RoyalPlum.copy(alpha = 0.14f),
                    shape = CircleShape
                )
        )

        // Decorative Soft Lavender & Plum accents (bottom-left)
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-76).dp, y = 68.dp)
                .clip(CircleShape)
                .background(RoyalPlum.copy(alpha = 0.08f))
        )
        Box(
            modifier = Modifier
                .size(120.dp)
                .align(Alignment.BottomStart)
                .offset(x = 32.dp, y = 44.dp)
                .clip(CircleShape)
                .background(SoftLavender.copy(alpha = 0.22f))
        )

        // Centered brand lockup
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Soft lavender halo behind the logo
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            ) {
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .clip(CircleShape)
                        .background(SoftLavender.copy(alpha = 0.26f))
                )
                FamilygridLogo(size = 104.dp)
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Familygrid",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                ),
                color = RoyalPlum,
                modifier = Modifier.alpha(textAlpha.value)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Thin lavender divider accent
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 3.dp)
                    .alpha(textAlpha.value)
                    .clip(CircleShape)
                    .background(SoftLavender)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Save family clothing sizes by brand.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = PlumMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(textAlpha.value)
            )
        }

        // Subtle pulsing dots at the bottom
        PulsingLoadingDots(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 56.dp)
                .alpha(textAlpha.value)
        )
    }
}

@Composable
private fun PulsingLoadingDots(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "splash_dots")
    val dot1 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1"
    )
    val dot2 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, delayMillis = 180, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2"
    )
    val dot3 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, delayMillis = 360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot3"
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .alpha(dot1)
                .clip(CircleShape)
                .background(RoyalPlum)
        )
        Box(
            modifier = Modifier
                .size(8.dp)
                .alpha(dot2)
                .clip(CircleShape)
                .background(SoftLavender)
        )
        Box(
            modifier = Modifier
                .size(8.dp)
                .alpha(dot3)
                .clip(CircleShape)
                .background(RoyalPlum)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashScreenPreview() {
    FamilygridTheme(darkTheme = false) {
        SplashScreen(
            isAuthenticated = false,
            onNavigateToLogin = {},
            onNavigateToDashboard = {}
        )
    }
}
