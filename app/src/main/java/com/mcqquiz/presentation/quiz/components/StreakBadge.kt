package com.mcqquiz.presentation.quiz.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mcqquiz.presentation.theme.StreakAmber

/**
 * Flame badge showing the current streak.
 *
 * Dimmed while below the threshold; once the streak hits 3 it "lights up"
 * with an amber tint and a gentle infinite pulse — engaging but unobtrusive.
 */
@Composable
fun StreakBadge(
    streak: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val flameColor by animateColorAsState(
        targetValue = if (isActive) StreakAmber else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 350),
        label = "flameColor",
    )

    val pulse by rememberInfiniteTransition(label = "streakPulse").animateFloat(
        initialValue = 1f,
        targetValue = if (isActive) 1.18f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseScale",
    )

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(
                if (isActive) StreakAmber.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics {
                contentDescription = if (isActive) {
                    "Streak active, $streak correct in a row"
                } else {
                    "Streak, $streak correct in a row"
                }
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = null,
            tint = flameColor,
            modifier = Modifier
                .size(18.dp)
                .scale(pulse),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "x$streak",
            style = MaterialTheme.typography.labelLarge,
            color = flameColor,
        )
    }
}
