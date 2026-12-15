package id.ac.binus.bloommts.ui.components.button

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.ui.theme.Mint
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextTertiary

private val DisabledContainer = Color(0xFFE5E3E8)
private val DisabledShadow = Color(0xFFC2C2C6)

@Composable
fun CustomElevatedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backgroundColor: Color = Mint,
    contentColor: Color = Color.White,
    shadowColor: Color = MintDark,
    outlineColor: Color? = null,
    height: Dp = 56.dp,
    shadowDepth: Dp = 6.dp,
    cornerRadius: Dp = 64.dp,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()
    val haptic = LocalHapticFeedback.current
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) shadowDepth else 0.dp,
        animationSpec = tween(durationMillis = 80),
        label = "buttonPress"
    )

    val containerColor = if (enabled) backgroundColor else DisabledContainer
    val depthColor = if (enabled) shadowColor else DisabledShadow
    val labelColor = if (enabled) contentColor else TextTertiary

    Row(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .drawBehind {
                val depth = shadowDepth.toPx()
                val press = pressOffset.toPx()
                val faceSize = Size(size.width, size.height - depth)
                val radius = minOf(cornerRadius.toPx(), faceSize.height / 2)
                val corner = CornerRadius(radius)

                // Dasar tombol
                drawRoundRect(depthColor, Offset(0f, depth), faceSize, corner)
                // Penyambung sisi kiri dan kanan
                drawRect(
                    color = depthColor,
                    topLeft = Offset(0f, press + radius),
                    size = Size(size.width, depth - press)
                )
                // Permukaan atas
                drawRoundRect(containerColor, Offset(0f, press), faceSize, corner)

                // Outline ke arah dalam, outline fokus diprioritaskan
                val border = when {
                    isFocused -> TextPrimary
                    outlineColor == null -> null
                    enabled -> outlineColor
                    else -> lerp(outlineColor, Color.White, 0.5f)
                }
                border?.let { color ->
                    val stroke = 2.dp.toPx()
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(stroke / 2, press + stroke / 2),
                        size = Size(faceSize.width - stroke, faceSize.height - stroke),
                        cornerRadius = CornerRadius(radius - stroke / 2),
                        style = Stroke(width = stroke)
                    )
                }
            }
            .padding(bottom = shadowDepth)
            .offset { IntOffset(x = 0, y = pressOffset.roundToPx()) }
            .heightIn(min = height)
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides labelColor) {
            ProvideTextStyle(MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp)) {
                content()
            }
        }
    }
}

