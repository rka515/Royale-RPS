package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AvatarOption
import com.example.model.RpsMove
import com.example.ui.theme.RoyaleThemeTokens

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    glowColor: Color? = null,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = RoyaleThemeTokens.palette
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveBorder = borderColor ?: palette.glassBorder
    val baseModifier = modifier
        .then(
            if (glowColor != null) {
                Modifier.shadow(
                    elevation = 14.dp,
                    shape = shape,
                    ambientColor = glowColor.copy(alpha = 0.35f),
                    spotColor = glowColor.copy(alpha = 0.45f)
                )
            } else {
                Modifier.shadow(
                    elevation = 8.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.3f),
                    spotColor = Color.Black.copy(alpha = 0.3f)
                )
            }
        )
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    palette.cardElevated.copy(alpha = if (palette.isDark) 0.88f else 0.96f),
                    palette.cardSurface.copy(alpha = if (palette.isDark) 0.92f else 0.98f)
                )
            )
        )
        .border(
            BorderStroke(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        effectiveBorder.copy(alpha = 0.55f),
                        effectiveBorder.copy(alpha = 0.14f)
                    )
                )
            ),
            shape = shape
        )
        .drawBehind {
            // Subtle glossy top specular reflection strip
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (palette.isDark) 0.10f else 0.35f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.32f
                ),
                cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
                size = Size(size.width, size.height * 0.32f)
            )
        }
        .then(
            if (onClick != null) {
                Modifier.clickable(onClick = onClick)
            } else {
                Modifier
            }
        )
        .padding(contentPadding)

    Box(modifier = baseModifier, content = content)
}

@Composable
fun Glossy3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    primaryStyle: Boolean = true,
    accentColor: Color? = null,
    height: Dp = 56.dp
) {
    val palette = RoyaleThemeTokens.palette
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val topColor = when {
        !enabled -> palette.cardSurface
        accentColor != null -> accentColor
        primaryStyle -> palette.electricLime
        else -> palette.cardElevated
    }
    val bottomLipColor = when {
        !enabled -> palette.bgPrimary
        accentColor != null -> accentColor.copy(
            red = (accentColor.red * 0.6f).coerceIn(0f, 1f),
            green = (accentColor.green * 0.6f).coerceIn(0f, 1f),
            blue = (accentColor.blue * 0.6f).coerceIn(0f, 1f)
        )
        primaryStyle -> palette.neonGreen.copy(
            red = (palette.neonGreen.red * 0.55f).coerceIn(0f, 1f),
            green = (palette.neonGreen.green * 0.55f).coerceIn(0f, 1f),
            blue = (palette.neonGreen.blue * 0.55f).coerceIn(0f, 1f)
        )
        else -> palette.bgPrimary
    }
    val contentColor = when {
        !enabled -> palette.textSecondary.copy(alpha = 0.5f)
        primaryStyle || accentColor != null -> Color(0xFF031B13)
        else -> palette.textPrimary
    }

    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled) 4.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "btn_offset"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "btn_scale"
    )
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .heightIn(min = height + 4.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        // 3D Base Lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .clip(shape)
                .background(bottomLipColor)
        )

        // Glossy Face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset - 4.dp)
                .align(Alignment.BottomCenter)
                .shadow(
                    elevation = if (primaryStyle && enabled) 12.dp else 4.dp,
                    shape = shape,
                    ambientColor = topColor.copy(alpha = 0.55f),
                    spotColor = topColor.copy(alpha = 0.65f)
                )
                .clip(shape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            topColor,
                            topColor.copy(
                                red = (topColor.red * 0.88f).coerceIn(0f, 1f),
                                green = (topColor.green * 0.92f).coerceIn(0f, 1f),
                                blue = (topColor.blue * 0.88f).coerceIn(0f, 1f)
                            )
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = if (primaryStyle) Color.White.copy(alpha = 0.45f) else palette.glassBorder,
                    shape = shape
                )
                .drawBehind {
                    // Glossy pill highlight across upper half
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (primaryStyle) 0.34f else 0.14f),
                                Color.Transparent
                            )
                        ),
                        topLeft = Offset(4.dp.toPx(), 2.dp.toPx()),
                        size = Size(size.width - 8.dp.toPx(), size.height * 0.44f),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ChoiceMoveButton(
    move: RpsMove,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = RoyaleThemeTokens.palette
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val accent = when (move) {
        RpsMove.ROCK -> palette.electricLime
        RpsMove.PAPER -> palette.neonGreen
        RpsMove.SCISSORS -> palette.goldAccent
    }

    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled) 4.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "choice_offset"
    )
    val scale by animateFloatAsState(
        targetValue = when {
            pressed && enabled -> 0.94f
            selected -> 1.04f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "choice_scale"
    )

    val shape = RoundedCornerShape(22.dp)
    val testTag = "choice_${move.name.lowercase()}"

    Box(
        modifier = modifier
            .testTag(testTag)
            .height(114.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        // 3D shadow lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .align(Alignment.BottomCenter)
                .clip(shape)
                .background(if (selected) accent.copy(alpha = 0.65f) else palette.bgPrimary)
        )

        // Face
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .offset(y = pressOffset - 4.dp)
                .align(Alignment.BottomCenter)
                .shadow(
                    elevation = if (selected) 16.dp else 8.dp,
                    shape = shape,
                    ambientColor = accent.copy(alpha = if (selected) 0.55f else 0.25f),
                    spotColor = accent.copy(alpha = if (selected) 0.65f else 0.25f)
                )
                .clip(shape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (selected) {
                            listOf(accent.copy(alpha = 0.30f), palette.cardSurface)
                        } else {
                            listOf(palette.cardElevated, palette.cardSurface)
                        }
                    )
                )
                .border(
                    width = if (selected) 2.dp else 1.2.dp,
                    color = if (selected) accent else accent.copy(alpha = if (enabled) 0.45f else 0.16f),
                    shape = shape
                )
                .drawBehind {
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        ),
                        size = Size(size.width, size.height * 0.42f),
                        cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
                    )
                }
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            HandGestureIcon(
                move = move,
                accentColor = accent,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = move.label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                ),
                color = if (enabled || selected) palette.textPrimary else palette.textSecondary.copy(alpha = 0.5f),
                maxLines = 1
            )
        }
    }
}

@Composable
fun PlayerAvatarBadge(
    avatar: AvatarOption,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val palette = RoyaleThemeTokens.palette
    val icon = when (avatar) {
        AvatarOption.NEON_FIST -> Icons.Rounded.SportsMma
        AvatarOption.CROWN_ACE -> Icons.Rounded.AutoAwesome
        AvatarOption.CYBER_VISOR -> Icons.Rounded.Shield
        AvatarOption.LIGHTNING_BOLT -> Icons.Rounded.Bolt
        AvatarOption.TROPHY_STAR -> Icons.Rounded.Star
    }
    val tint = when (avatar) {
        AvatarOption.NEON_FIST -> palette.electricLime
        AvatarOption.CROWN_ACE -> palette.goldAccent
        AvatarOption.CYBER_VISOR -> palette.drawAqua
        AvatarOption.LIGHTNING_BOLT -> palette.neonGreen
        AvatarOption.TROPHY_STAR -> palette.goldAccent
    }
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = palette.cardElevated,
        border = BorderStroke(2.dp, tint.copy(alpha = 0.85f)),
        shadowElevation = 6.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = "Player avatar",
                tint = tint,
                modifier = Modifier.size(size * 0.54f)
            )
        }
    }
}

@Composable
fun RoyaleLogoBadge(modifier: Modifier = Modifier) {
    val palette = RoyaleThemeTokens.palette
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = RoundedCornerShape(12.dp),
            color = palette.electricLime,
            shadowElevation = 8.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFF031B13),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = "ROYALE RPS",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                ),
                color = palette.textPrimary
            )
            Text(
                text = "ROCK • PAPER • SCISSORS",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = palette.electricLime
            )
        }
    }
}
