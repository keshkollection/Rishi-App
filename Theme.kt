package com.rishi.neetos

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

// Light pastel tokens (default / signature theme)
internal val AppBg = Color(0xFFF7F5FC)
internal val AppSurface = Color(0xFFFFFFFF)
internal val AppSurfaceSoft = Color(0xFFEAE4FA)
internal val AppLavender = Color(0xFFCBB8FF)
internal val AppPink = Color(0xFFF4B8EF)
internal val AppYellow = Color(0xFFFFE27A)
internal val AppInk = Color(0xFF16151C)
internal val AppMuted = Color(0xFF6E6C7A)
internal val AppBorder = Color(0xFFE6E1F2)
internal val AppNavInactive = Color(0xFFBDBBCB)
internal val AppMint = Color(0xFFD5F0DC)
internal val AppSky = Color(0xFFCFE6FF)

@Immutable
internal data class AppPalette(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceSoft: Color,
    val lavender: Color,
    val pink: Color,
    val yellow: Color,
    val mint: Color,
    val sky: Color,
    val ink: Color,
    val onAccent: Color,
    val muted: Color,
    val border: Color,
    val navBg: Color,
    val navInactive: Color
)

internal val LightPalette = AppPalette(
    isDark = false,
    bg = AppBg,
    surface = AppSurface,
    surfaceSoft = AppSurfaceSoft,
    lavender = AppLavender,
    pink = AppPink,
    yellow = AppYellow,
    mint = AppMint,
    sky = AppSky,
    ink = AppInk,
    onAccent = AppInk,
    muted = AppMuted,
    border = AppBorder,
    navBg = AppInk,
    navInactive = AppNavInactive
)

internal val DarkPalette = AppPalette(
    isDark = true,
    bg = Color(0xFF14131A),
    surface = Color(0xFF1F1D28),
    surfaceSoft = Color(0xFF2B2838),
    lavender = Color(0xFFC7B4FF),
    pink = Color(0xFFEDA9E7),
    yellow = Color(0xFFF5D873),
    mint = Color(0xFFAADBB8),
    sky = Color(0xFFADD0F5),
    ink = Color(0xFFF4F2FA),
    onAccent = Color(0xFF16151C),
    muted = Color(0xFF9F9CB0),
    border = Color(0xFF312E40),
    navBg = Color(0xFF22202E),
    navInactive = Color(0xFF9A96AD)
)

internal val LocalAppPalette = staticCompositionLocalOf { LightPalette }

internal fun colorSchemeFor(p: AppPalette): ColorScheme = if (p.isDark) {
    darkColorScheme(
        primary = p.lavender,
        onPrimary = p.onAccent,
        primaryContainer = p.surfaceSoft,
        onPrimaryContainer = p.ink,
        secondary = p.pink,
        onSecondary = p.onAccent,
        tertiary = p.yellow,
        onTertiary = p.onAccent,
        background = p.bg,
        onBackground = p.ink,
        surface = p.surface,
        onSurface = p.ink,
        surfaceVariant = p.surfaceSoft,
        onSurfaceVariant = p.muted,
        outline = p.border
    )
} else {
    lightColorScheme(
        primary = p.ink,
        onPrimary = Color.White,
        primaryContainer = p.lavender,
        onPrimaryContainer = p.onAccent,
        secondary = p.lavender,
        onSecondary = p.onAccent,
        secondaryContainer = p.pink,
        onSecondaryContainer = p.onAccent,
        tertiary = p.yellow,
        onTertiary = p.onAccent,
        background = p.bg,
        onBackground = p.ink,
        surface = p.surface,
        onSurface = p.ink,
        surfaceVariant = p.surfaceSoft,
        onSurfaceVariant = p.muted,
        outline = p.border
    )
}

internal val RishiColorScheme = colorSchemeFor(LightPalette)

internal val RishiTypography = Typography().run {
    fun TextStyle.w(x: FontWeight) = copy(fontWeight = x)
    val m = FontWeight.SemiBold
    val b = FontWeight.Bold
    val x = FontWeight.ExtraBold
    copy(
        displayLarge = displayLarge.w(x).copy(letterSpacing = (-0.8).sp),
        displayMedium = displayMedium.w(x).copy(letterSpacing = (-0.6).sp),
        displaySmall = displaySmall.w(x).copy(letterSpacing = (-0.4).sp),
        headlineLarge = headlineLarge.w(x).copy(letterSpacing = (-0.5).sp),
        headlineMedium = headlineMedium.w(x).copy(letterSpacing = (-0.4).sp),
        headlineSmall = headlineSmall.w(x).copy(letterSpacing = (-0.3).sp),
        titleLarge = titleLarge.w(x).copy(letterSpacing = (-0.2).sp),
        titleMedium = titleMedium.w(b),
        titleSmall = titleSmall.w(b),
        bodyLarge = bodyLarge.w(m).copy(lineHeight = TextUnit.Unspecified),
        bodyMedium = bodyMedium.w(m),
        bodySmall = bodySmall.w(m),
        labelLarge = labelLarge.w(b),
        labelMedium = labelMedium.w(b),
        labelSmall = labelSmall.w(b)
    )
}

internal fun Modifier.pressBounce(pressedScale: Float = 0.96f): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pressScale"
    )
    this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    pressed = true
                    tryAwaitRelease()
                    pressed = false
                }
            )
        }
}

@Composable
internal fun TargetBullseye(modifier: Modifier = Modifier, tint: Color = AppInk) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w * 0.44f, h * 0.56f)
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
        drawCircle(color = tint, radius = w * 0.36f, center = center, style = stroke)
        drawCircle(color = tint, radius = w * 0.21f, center = center, style = stroke)
        drawCircle(color = tint, radius = w * 0.085f, center = center)

        // Arrow shaft pointing to bullseye center from top-right
        val tail = Offset(w * 0.84f, h * 0.16f)
        drawLine(color = tint, start = center, end = tail, strokeWidth = w * 0.075f, cap = StrokeCap.Round)
        // Feather fletchings
        drawLine(color = tint, start = Offset(w * 0.72f, h * 0.28f), end = Offset(w * 0.72f, h * 0.12f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
        drawLine(color = tint, start = Offset(w * 0.72f, h * 0.28f), end = Offset(w * 0.88f, h * 0.28f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
    }
}
