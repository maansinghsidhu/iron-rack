package io.appfactory.ironrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Competition Calibrated Plate Accents
val PlateCrimson = Color(0xFFDC2626)
val PlateCrimsonBright = Color(0xFFEF4444)
val PlateCobalt = Color(0xFF2563EB)
val PlateCobaltBright = Color(0xFF3B82F6)
val PlateGold = Color(0xFFEAB308)
val PlateGoldDark = Color(0xFFB45309)
val PlateEmerald = Color(0xFF16A34A)
val PlateChalk = Color(0xFFE5E7EB)
val PlateIron = Color(0xFF1F2937)
val PlateChrome = Color(0xFF9CA3AF)

// Forged Iron Graphite Dark Surfaces
val CastIronGraphite = Color(0xFF131518)
val RackSteelLow = Color(0xFF1A1D22)
val SleeveSlate = Color(0xFF21252C)
val KnurledPanelHigh = Color(0xFF2A2F38)
val ChalkWhiteInk = Color(0xFFF2F0EB)
val BrushedSteelMuted = Color(0xFF9CA3AF)
val SteelOutline = Color(0xFF343A46)

// Chalkboard Linen Light Surfaces
val ChalkLinen = Color(0xFFF5F3EE)
val GymPaperLow = Color(0xFFECE9E1)
val StampedCard = Color(0xFFE4E0D5)
val ElevatedSlateLight = Color(0xFFDAD5C8)
val GraphiteSecondary = Color(0xFF4B5563)
val LinenOutline = Color(0xFFC8C3B6)

val IronRackDarkColors =
    darkColorScheme(
        primary = PlateCrimson,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF451417),
        onPrimaryContainer = Color(0xFFFFDAD8),
        secondary = PlateCobalt,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF172B4D),
        onSecondaryContainer = Color(0xFFD6E4FF),
        tertiary = PlateGold,
        onTertiary = Color(0xFF1F1600),
        tertiaryContainer = Color(0xFF3D3006),
        onTertiaryContainer = Color(0xFFFEF08A),
        background = CastIronGraphite,
        onBackground = ChalkWhiteInk,
        surface = CastIronGraphite,
        onSurface = ChalkWhiteInk,
        surfaceContainerLowest = Color(0xFF0E1013),
        surfaceContainerLow = RackSteelLow,
        surfaceContainer = SleeveSlate,
        surfaceContainerHigh = KnurledPanelHigh,
        surfaceContainerHighest = Color(0xFF323842),
        surfaceVariant = SleeveSlate,
        onSurfaceVariant = BrushedSteelMuted,
        outline = SteelOutline,
        outlineVariant = Color(0xFF262B34),
        error = Color(0xFFF87171),
        onError = Color(0xFF450A0A),
    )

val IronRackLightColors =
    lightColorScheme(
        primary = Color(0xFFB91C1C),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFEE2E2),
        onPrimaryContainer = Color(0xFF7F1D1D),
        secondary = Color(0xFF1D4ED8),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFDBEAFE),
        onSecondaryContainer = Color(0xFF1E3A8A),
        tertiary = Color(0xFF92400E),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFEF3C7),
        onTertiaryContainer = Color(0xFF78350F),
        background = ChalkLinen,
        onBackground = CastIronGraphite,
        surface = ChalkLinen,
        onSurface = CastIronGraphite,
        surfaceContainerLowest = Color(0xFFFBF9F5),
        surfaceContainerLow = GymPaperLow,
        surfaceContainer = StampedCard,
        surfaceContainerHigh = ElevatedSlateLight,
        surfaceContainerHighest = Color(0xFFD0CABC),
        surfaceVariant = StampedCard,
        onSurfaceVariant = GraphiteSecondary,
        outline = LinenOutline,
        outlineVariant = Color(0xFFDDD8CC),
        error = Color(0xFFB91C1C),
        onError = Color.White,
    )

@Composable
fun accentPrimaryTextColor(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
        Color(0xFFF87171)
    } else {
        MaterialTheme.colorScheme.primary
    }

@Composable
fun accentSecondaryTextColor(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
        Color(0xFF93C5FD)
    } else {
        MaterialTheme.colorScheme.secondary
    }
