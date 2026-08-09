package com.example.publicstatus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WhatsAppTeal = Color(0xFF075E54)
private val WhatsAppGreen = Color(0xFF25D366)
private val WhatsAppLightGreen = Color(0xFFDCF8C6)
private val WhatsAppBlue = Color(0xFF34B7F1)

private val AppColorScheme = lightColorScheme(
    primary = WhatsAppTeal,
    onPrimary = Color.White,
    primaryContainer = WhatsAppLightGreen,
    onPrimaryContainer = Color(0xFF075E54),
    secondary = WhatsAppGreen,
    onSecondary = Color.White,
    background = Color(0xFFF0F2F5), // Light grey background like WhatsApp
    onBackground = Color(0xFF1C1B1F),
    surface = Color.White,
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFF0F2F5),
    onSurfaceVariant = Color(0xFF667781),
    error = Color(0xFFD32F2F),
    onError = Color.White,
    outline = Color(0xFFE9EDEF)
)

@Composable
fun PublicStatusTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}
