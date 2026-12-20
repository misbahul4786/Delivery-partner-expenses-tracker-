package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Dark Palette — Liquid Midnight Obsidian & Neon Emerald
val DarkBackground = Color(0xFF070D14)
val DarkSurface = Color(0xFF0E1724)
val DarkSurfaceVariant = Color(0xFF152234)
val DarkGlassSurface = Color(0xCC111D2D)
val DarkGlassBorder = Color(0x336EE7B7)
val DarkPrimary = Color(0xFF00E5A3)
val DarkOnPrimary = Color(0xFF002116)
val DarkPrimaryContainer = Color(0xFF004D36)
val DarkOnPrimaryContainer = Color(0xFFA7F3D0)
val DarkSecondary = Color(0xFFFFB703)
val DarkOnSecondary = Color(0xFF281900)
val DarkSecondaryContainer = Color(0xFF4D3400)
val DarkOnSecondaryContainer = Color(0xFFFFE08A)
val DarkTertiary = Color(0xFF38BDF8)
val DarkOnTertiary = Color(0xFF002030)
val DarkTertiaryContainer = Color(0xFF0A3B54)
val DarkOnTertiaryContainer = Color(0xFFBAE6FD)
val DarkError = Color(0xFFFB7185)
val DarkOnError = Color(0xFF3F0010)
val DarkTextPrimary = Color(0xFFF1F5F9)
val DarkTextSecondary = Color(0xFF94A3B8)

// Light Palette — Crisp Frosted Slate & Deep Emerald
val LightBackground = Color(0xFFF2F6FA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE6EEF6)
val LightGlassSurface = Color(0xE6FFFFFF)
val LightGlassBorder = Color(0x33059669)
val LightPrimary = Color(0xFF008F63)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFD1FAE5)
val LightOnPrimaryContainer = Color(0xFF003824)
val LightSecondary = Color(0xFFD97706)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFEF3C7)
val LightOnSecondaryContainer = Color(0xFF451A03)
val LightTertiary = Color(0xFF0284C7)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFE0F2FE)
val LightOnTertiaryContainer = Color(0xFF082F49)
val LightError = Color(0xFFE11D48)
val LightOnError = Color(0xFFFFFFFF)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF475569)

// Semantic Financial Colors
val ProfitGreen = Color(0xFF10B981)
val ExpenseRose = Color(0xFFF43F5E)
val PendingAmber = Color(0xFFF59E0B)
val ElectricBlue = Color(0xFF38BDF8)

// Delivery Platform Brand Accents
fun platformColor(platform: String): Color = when (platform.trim().lowercase()) {
    "blinkit" -> Color(0xFFF8CB46)
    "zomato" -> Color(0xFFE23744)
    "swiggy" -> Color(0xFFFC8019)
    "zepto" -> Color(0xFF8B5CF6)
    "instamart" -> Color(0xFF14B8A6)
    "rapido" -> Color(0xFFFACC15)
    else -> Color(0xFF64748B)
}
