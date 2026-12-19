package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Subject
import com.example.ui.theme.LocalNotebookColors

@Composable
fun Subject.accentColor(): Color {
    val c = LocalNotebookColors.current
    return when (this) {
        Subject.PHYSICS -> c.physics
        Subject.CHEMISTRY -> c.chemistry
        Subject.MATHS -> c.maths
    }
}

@Composable
fun Subject.softContainerColor(): Color {
    val c = LocalNotebookColors.current
    return when (this) {
        Subject.PHYSICS -> c.physicsSoft
        Subject.CHEMISTRY -> c.chemistrySoft
        Subject.MATHS -> c.mathsSoft
    }
}

/**
 * Signature dot-grid notebook paper background matching the HTML prototype.
 */
fun Modifier.dotGridBackground(
    backgroundColor: Color,
    dotColor: Color,
    spacing: Dp = 22.dp,
    dotRadius: Dp = 1.4.dp
): Modifier = this.drawBehind {
    drawRect(color = backgroundColor)
    val stepPx = spacing.toPx()
    val radiusPx = dotRadius.toPx()
    var y = stepPx / 2f
    while (y < size.height) {
        var x = stepPx / 2f
        while (x < size.width) {
            drawCircle(
                color = dotColor,
                radius = radiusPx,
                center = Offset(x, y)
            )
            x += stepPx
        }
        y += stepPx
    }
}

/**
 * Hard neo-brutalist card with thick ink border, optional left subject stripe, and solid offset shadow.
 */
@Composable
fun NeoCard(
    modifier: Modifier = Modifier,
    containerColor: Color = LocalNotebookColors.current.card,
    borderColor: Color = LocalNotebookColors.current.ink,
    shadowColor: Color = LocalNotebookColors.current.shadow,
    borderWidth: Dp = 2.dp,
    cornerRadius: Dp = 14.dp,
    shadowOffset: Dp = 4.dp,
    stripeColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .drawBehind {
                val offsetPx = shadowOffset.toPx()
                val cr = cornerRadius.toPx()
                drawRoundRect(
                    color = shadowColor,
                    topLeft = Offset(offsetPx, offsetPx),
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(cr, cr)
                )
            }
            .clip(shape)
            .background(containerColor)
            .then(
                if (stripeColor != null) {
                    Modifier.drawBehind {
                        drawRect(
                            color = stripeColor,
                            topLeft = Offset.Zero,
                            size = Size(8.dp.toPx(), size.height)
                        )
                    }
                } else {
                    Modifier
                }
            )
            .border(borderWidth, borderColor, shape)
    ) {
        if (stripeColor != null) {
            Box(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .fillMaxWidth(),
                content = content
            )
        } else {
            content()
        }
    }
}

/**
 * Playful Neo-Brutalist pill button/chip with spring press depression into its offset shadow.
 */
@Composable
fun NeoPillButton(
    text: String,
    selected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedBg: Color = LocalNotebookColors.current.ink,
    selectedText: Color = LocalNotebookColors.current.bg,
    unselectedBg: Color = LocalNotebookColors.current.card,
    unselectedText: Color = LocalNotebookColors.current.ink,
    accentDot: Color? = null,
    leadingContent: (@Composable () -> Unit)? = null
) {
    val colors = LocalNotebookColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (pressed) 2.dp else 0.dp,
        animationSpec = spring(stiffness = 700f),
        label = "pill_press"
    )
    val shadowShift = (2.dp - pressOffset).coerceAtLeast(0.dp)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .padding(end = 2.dp, bottom = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset(x = pressOffset, y = pressOffset)
                .drawBehind {
                    val shift = shadowShift.toPx()
                    if (shift > 0f) {
                        val cr = size.height / 2f
                        drawRoundRect(
                            color = colors.shadow,
                            topLeft = Offset(shift, shift),
                            size = size,
                            cornerRadius = CornerRadius(cr, cr)
                        )
                    }
                }
                .clip(CircleShape)
                .background(if (selected) selectedBg else unselectedBg)
                .border(2.dp, colors.ink, CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    role = Role.Button,
                    onClick = onClick
                )
                .defaultMinSize(minHeight = 36.dp)
                .padding(horizontal = 14.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (leadingContent != null) {
                    leadingContent()
                } else if (accentDot != null) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (selected) selectedText else accentDot)
                    )
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) selectedText else unselectedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Compact crisp tag pill matching the HTML prototype `.tag` / `.hi`.
 */
@Composable
fun NeoTag(
    text: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    backgroundColor: Color? = null,
    contentColor: Color? = null,
    borderColor: Color? = null
) {
    val c = LocalNotebookColors.current
    val bg = when {
        backgroundColor != null -> backgroundColor
        highlighted -> c.highlight
        else -> c.card
    }
    val fg = when {
        contentColor != null -> contentColor
        highlighted -> c.highlightInk
        else -> c.ink
    }
    val border = borderColor ?: if (highlighted) c.highlightInk else c.ink

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.3.dp, border)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = fg,
            maxLines = 1
        )
    }
}

/**
 * Highlighter-underlined title matching `background: linear-gradient(transparent 62%, var(--hl) 62%)`.
 */
@Composable
fun HighlighterTitle(
    text: String,
    modifier: Modifier = Modifier,
    highlightColor: Color = LocalNotebookColors.current.highlight,
    textColor: Color = LocalNotebookColors.current.ink,
    textStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineLarge
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(bottom = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.38f)
                    .align(Alignment.BottomStart)
                    .background(highlightColor, RoundedCornerShape(3.dp))
            )
        }
        Text(
            text = text,
            style = textStyle,
            color = textColor,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}

/**
 * Thick ink-bordered highlighter progress bar matching `.pct` / `.pct i`.
 */
@Composable
fun NeoProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    fillColor: Color = LocalNotebookColors.current.highlight,
    trackColor: Color = LocalNotebookColors.current.card,
    height: Dp = 14.dp
) {
    val c = LocalNotebookColors.current
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor)
            .border(2.dp, c.ink, CircleShape)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(clamped)
                    .background(fillColor)
            )
        }
    }
}

/**
 * Rounded crisp Neo-Brutalist checkbox with guaranteed 48dp touch target.
 */
@Composable
fun NeoCheckbox(
    checked: Boolean,
    accentColor: Color,
    contentDescription: String,
    onCheckedChange: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalNotebookColors.current
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                role = Role.Checkbox,
                onClickLabel = contentDescription,
                onClick = onCheckedChange
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (checked) accentColor else c.card)
                .border(2.dp, c.ink, RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Text(
                    text = "✓",
                    color = if (c.isDark && accentColor == c.highlight) c.highlightInk else Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
