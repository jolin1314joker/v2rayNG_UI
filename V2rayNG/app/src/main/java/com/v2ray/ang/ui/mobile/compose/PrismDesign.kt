package com.v2ray.ang.ui.mobile.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object PrismTokens {
    const val DefaultPrimaryHex: Long = 0xFFF44847L

    val PresetAccentColors: List<Long> = listOf(
        0xFFF44847L, // FlClash Coral Red
        0xFF007AFFL, // iOS Blue
        0xFFCB30E0L, // Purple
        0xFFFF2D55L, // Pink
        0xFFFF8D28L, // Orange
        0xFFFFCC00L, // Yellow
        0xFF34C759L, // Green
        0xFF8E8E93L, // Graphite
    )

    val Success = Color(0xFF34C759)
    val Warning = Color(0xFFFF8D28)
    val Error = Color(0xFFFF383C)
    val ErrorDark = Color(0xFFFF4245)
}

object PrismCorner {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 16.dp
    val lg: Dp = 20.dp
    val xl: Dp = 24.dp
    val listGroup: Dp = 26.dp
    val xxl: Dp = 28.dp
    val cardDesktop: Dp = 32.dp
    val cardMobile: Dp = 34.dp
    val alert: Dp = 34.dp
    val full: Dp = 9999.dp
}

object PrismMotion {
    val StandardEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val DeckEasing = CubicBezierEasing(0.2f, 0.9f, 0.25f, 1f)
    val OutBackEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

    const val ThemeCrossFadeMs = 200
    const val MidMs = 200
    const val CommonMs = 300
    const val MorphMs = 450

    val PressSpring = spring<Float>(dampingRatio = 0.593f, stiffness = 311f)
    val FollowSpring = spring<Float>(dampingRatio = 0.9f, stiffness = 1024f)
    val JellySpring = spring<Float>(dampingRatio = 0.4f, stiffness = 100f)
    val SearchSpring = spring<Float>(dampingRatio = 0.75f, stiffness = 390f)
    val SettleSpring = spring<Float>(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow)
}

@Immutable
data class PrismSurfaceColors(
    val page: Color,
    val card: Color,
    val block: Color,
    val inset: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outlineVariant: Color,
    val primary: Color,
    val onPrimary: Color,
    val isDark: Boolean,
    val isPureBlack: Boolean,
)

val LocalPrismSurface = staticCompositionLocalOf {
    PrismSurfaceColors(
        page = Color(0xFFF2F3F7),
        card = Color(0xFFFFFFFF),
        block = Color(0xFFECEEF2),
        inset = Color(0xFFE3E5EA),
        onSurface = Color(0xFF1A1C1E),
        onSurfaceVariant = Color(0xFF5E636B),
        outlineVariant = Color(0x14000000),
        primary = Color(PrismTokens.DefaultPrimaryHex),
        onPrimary = Color.White,
        isDark = false,
        isPureBlack = false,
    )
}

fun buildPrismSurfaceColors(
    primary: Color,
    onPrimary: Color,
    dark: Boolean,
    pureBlack: Boolean,
): PrismSurfaceColors {
    return if (!dark) {
        PrismSurfaceColors(
            page = Color(0xFFF2F3F7),
            card = Color(0xFFFFFFFF),
            block = Color(0xFFECEEF2),
            inset = Color(0xFFE3E5EA),
            onSurface = Color(0xFF1A1C1E),
            onSurfaceVariant = Color(0xFF5E636B),
            outlineVariant = Color(0x14000000),
            primary = primary,
            onPrimary = onPrimary,
            isDark = false,
            isPureBlack = false,
        )
    } else if (pureBlack) {
        PrismSurfaceColors(
            page = Color(0xFF000000),
            card = Color(0xFF121316),
            block = Color(0xFF1C1E22),
            inset = Color(0xFF272A30),
            onSurface = Color(0xFFF5F6F8),
            onSurfaceVariant = Color(0xFFA0A5B0),
            outlineVariant = Color(0x1FFFFFFF),
            primary = primary,
            onPrimary = onPrimary,
            isDark = true,
            isPureBlack = true,
        )
    } else {
        PrismSurfaceColors(
            page = Color(0xFF111316),
            card = Color(0xFF1E2025),
            block = Color(0xFF2A2D33),
            inset = Color(0xFF363941),
            onSurface = Color(0xFFF5F6F8),
            onSurfaceVariant = Color(0xFFA0A5B0),
            outlineVariant = Color(0x14FFFFFF),
            primary = primary,
            onPrimary = onPrimary,
            isDark = true,
            isPureBlack = false,
        )
    }
}

fun prismDelayColor(delayMillis: Long): Color = when {
    delayMillis < 0L -> PrismTokens.Error
    delayMillis < 600L -> PrismTokens.Success
    else -> PrismTokens.Warning
}

@Composable
fun Modifier.prismElasticPress(
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    pressedScale: Float = 0.96f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = PrismMotion.PressSpring,
        label = "elasticPressScale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun PrismLiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(PrismCorner.full),
    shadowElevation: Dp = 12.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val prism = LocalPrismSurface.current
    val fill = if (prism.isDark) {
        Color(0xEB1E2025)
    } else {
        Color(0xE8FDFDFD)
    }
    val rimBrush = Brush.verticalGradient(
        colors = if (prism.isDark) {
            listOf(
                Color.White.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.05f),
                Color.White.copy(alpha = 0.10f),
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.92f),
                Color.Black.copy(alpha = 0.06f),
                Color.White.copy(alpha = 0.50f),
            )
        }
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (prism.isDark) 0.55f else 0.14f),
                spotColor = Color.Black.copy(alpha = if (prism.isDark) 0.65f else 0.18f),
            )
            .clip(shape)
            .background(fill)
            .border(width = 0.75.dp, brush = rimBrush, shape = shape),
        content = content,
    )
}

@Composable
fun PrismTonalChip(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(PrismCorner.sm))
            .background(containerColor)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun buildCookiePath(
    cx: Float,
    cy: Float,
    baseRadius: Float,
    lobes: Int,
    amplitude: Float,
    rotationRad: Float,
    steps: Int = 120,
): Path {
    val path = Path()
    for (i in 0 until steps) {
        val theta = (i.toDouble() / steps) * 2.0 * PI
        val r = baseRadius * (1.0 + amplitude * cos(lobes * theta))
        val angle = theta + rotationRad
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

@Composable
fun CookieBackdrop(
    running: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val prism = LocalPrismSurface.current
    val progress by animateFloatAsState(
        targetValue = if (running) 1f else 0f,
        animationSpec = tween(durationMillis = PrismMotion.MorphMs, easing = PrismMotion.OutBackEasing),
        label = "cookieBackdropProgress",
    )
    val baseColor = lerp(
        prism.block,
        accentColor.copy(alpha = if (prism.isDark) 0.22f else 0.14f),
        progress.coerceIn(0f, 1f),
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = (size.minDimension / 2f) * (0.86f + 0.12f * progress)
        val rotation = ((2.0 * PI / 12.0) * progress).toFloat()
        val path = buildCookiePath(
            cx = cx,
            cy = cy,
            baseRadius = radius,
            lobes = 12,
            amplitude = 0.055f,
            rotationRad = rotation,
        )
        drawPath(path = path, color = baseColor)
    }
}

@Composable
fun CookieMorphToggle(
    running: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
) {
    val prism = LocalPrismSurface.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val morphProgress by animateFloatAsState(
        targetValue = if (running) 1f else 0f,
        animationSpec = tween(
            durationMillis = PrismMotion.MorphMs,
            easing = if (running) PrismMotion.OutBackEasing else PrismMotion.StandardEasing,
        ),
        label = "cookieMorph",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = PrismMotion.PressSpring,
        label = "cookiePress",
    )
    val containerColor by animateColorAsState(
        targetValue = if (running) prism.primary else prism.inset,
        animationSpec = tween(durationMillis = PrismMotion.CommonMs),
        label = "cookieColor",
    )
    val iconTint by animateColorAsState(
        targetValue = if (running) prism.onPrimary else prism.onSurface,
        animationSpec = tween(durationMillis = PrismMotion.CommonMs),
        label = "cookieIconColor",
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val clamped = morphProgress.coerceIn(0f, 1.15f)
            val amplitude = 0.085f * clamped.coerceAtLeast(0f)
            val baseRadius = (this.size.minDimension / 2f) * (1f - amplitude * 0.55f)
            val rotation = ((2.0 * PI / 9.0) * clamped).toFloat()
            val path = buildCookiePath(
                cx = cx,
                cy = cy,
                baseRadius = baseRadius,
                lobes = 9,
                amplitude = amplitude,
                rotationRad = rotation,
            )
            drawPath(path = path, color = containerColor)
        }
        Icon(
            painter = painterResource(
                if (running) R.drawable.ic_stop_24dp else R.drawable.ic_play_24dp
            ),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(size * 0.38f),
        )
    }
}

data class PrismDockDestination(
    val id: String,
    val label: String,
    val iconRes: Int,
)

@Composable
fun PrismFloatingDock(
    destinations: List<PrismDockDestination>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val prism = LocalPrismSurface.current
    val haptic = LocalHapticFeedback.current
    val count = destinations.size.coerceAtLeast(1)
    val safeSelected = selectedIndex.coerceIn(0, count - 1)

    PrismLiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 21.dp)
            .height(62.dp),
        shape = RoundedCornerShape(PrismCorner.full),
        shadowElevation = 14.dp,
    ) {
        androidx.compose.foundation.layout.BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val slotWidth = maxWidth / count
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * safeSelected,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                label = "dockIndicatorOffset",
            )

            // Active Glass Lens Indicator
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(PrismCorner.full))
                    .background(
                        if (prism.isDark) {
                            Color.White.copy(alpha = 0.14f)
                        } else {
                            prism.primary.copy(alpha = 0.12f)
                        }
                    )
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                destinations.forEachIndexed { index, item ->
                    val selected = index == safeSelected
                    val interaction = remember { MutableInteractionSource() }
                    val itemColor by animateColorAsState(
                        targetValue = if (selected) prism.primary else prism.onSurfaceVariant,
                        animationSpec = tween(PrismMotion.MidMs),
                        label = "dockItemColor",
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .prismElasticPress(interactionSource = interaction, pressedScale = 0.92f)
                            .clip(RoundedCornerShape(PrismCorner.full))
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(index)
                                },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            painter = painterResource(item.iconRes),
                            contentDescription = item.label,
                            tint = itemColor,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = itemColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
