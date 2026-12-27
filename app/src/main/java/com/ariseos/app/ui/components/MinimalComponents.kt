package com.ariseos.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ariseos.app.data.model.Pillar
import com.ariseos.app.ui.theme.AriseColors
import com.ariseos.app.ui.theme.AriseMono

@Composable
fun AriseCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    borderColor: Color = AriseColors.Border,
    backgroundColor: Color = AriseColors.Surface,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun MinimalProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
    fillColor: Color = AriseColors.AccentWhite,
    trackColor: Color = AriseColors.Track
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 320),
        label = "arise_progress"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height))
            .background(trackColor)
    ) {
        if (animated > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(height))
                    .background(fillColor)
            )
        }
    }
}

@Composable
fun MinimalCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    activeBorderColor: Color = AriseColors.AccentIce
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(shape)
            .background(if (checked) AriseColors.AccentWhite else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (checked) AriseColors.AccentWhite else activeBorderColor,
                shape = shape
            )
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = "Completed",
                tint = AriseColors.Background,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    trailingMono: String? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            fontFamily = AriseMono,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.4.sp,
            color = AriseColors.TextSecondary,
            modifier = Modifier.weight(1f)
        )
        if (trailingContent != null) {
            trailingContent()
        } else if (trailingMono != null) {
            Text(
                text = trailingMono,
                fontFamily = AriseMono,
                fontSize = 11.sp,
                color = AriseColors.TextSecondary
            )
        }
    }
}

@Composable
fun XpBadge(
    xp: Int,
    highlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (highlighted) AriseColors.SurfaceElevated else AriseColors.Background)
            .border(
                width = 1.dp,
                color = if (highlighted) AriseColors.AccentIce.copy(alpha = 0.6f) else AriseColors.Border,
                shape = shape
            )
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = "+$xp XP",
            fontFamily = AriseMono,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = if (highlighted) AriseColors.AccentIce else AriseColors.TextPrimary
        )
    }
}

fun pillarIcon(pillar: Pillar): ImageVector = when (pillar) {
    Pillar.PHYSIQUE -> Icons.Outlined.FitnessCenter
    Pillar.CAREER -> Icons.Outlined.WorkOutline
    Pillar.SOCIAL -> Icons.Outlined.Groups
    Pillar.CRAFT -> Icons.Outlined.Architecture
    Pillar.FOUNDATION -> Icons.Outlined.HomeWork
}
