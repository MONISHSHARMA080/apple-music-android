package com.applemusic.android.core.designsystem.liquid

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy

/**
 * Floating iOS 26 Liquid Glass container for navigation chrome only
 * (tab bar dock, mini-player, floating search pill, action controls).
 *
 * Never apply this to primary content cards, lists, or media grids.
 * On Android 13+ (AGSL RuntimeShader), renders real optical refraction/lensing
 * via Kyant0 Backdrop. On older API levels, gracefully falls back to a legible
 * high-contrast frosted surface.
 */
@Composable
fun LiquidGlassSurface(
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    refractionHeight: Dp = 12.dp,
    refractionAmount: Dp = 24.dp,
    blurRadius: Dp = 8.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val surfaceTint = if (isDark) Color(0x661C1C1E) else Color(0x88FFFFFF)
    val rimHighlight = if (isDark) Color(0x33FFFFFF) else Color(0x66FFFFFF)

    val glassModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        modifier
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    vibrancy()
                    blur(blurRadius.toPx())
                    lens(
                        refractionHeight = refractionHeight.toPx(),
                        refractionAmount = refractionAmount.toPx(),
                    )
                },
                onDrawSurface = {
                    drawRect(surfaceTint)
                },
            )
            .border(width = 0.75.dp, color = rimHighlight, shape = shape)
    } else {
        val fallbackSurface = if (isDark) Color(0xE61C1C1E) else Color(0xEBF2F2F7)
        modifier
            .clip(shape)
            .background(fallbackSurface)
            .border(width = 0.75.dp, color = rimHighlight, shape = shape)
    }

    Box(modifier = glassModifier, content = content)
}
