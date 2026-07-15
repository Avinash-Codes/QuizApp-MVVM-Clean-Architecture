package com.mcqquiz.presentation.quiz.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.mcqquiz.presentation.quiz.Reveal
import com.mcqquiz.presentation.theme.CorrectGreen
import com.mcqquiz.presentation.theme.WrongRed

/** Visual state an option can be in during/after the answer reveal. */
private enum class OptionVisual { NEUTRAL, CORRECT, WRONG, DIMMED }

private fun visualFor(index: Int, reveal: Reveal?): OptionVisual = when {
    reveal == null -> OptionVisual.NEUTRAL
    index == reveal.correctIndex -> OptionVisual.CORRECT
    index == reveal.selectedIndex -> OptionVisual.WRONG
    else -> OptionVisual.DIMMED
}

/**
 * A single answer option. During the reveal phase the correct option turns
 * green, a wrong selection turns red, and the rest dim out.
 */
@Composable
fun OptionCard(
    text: String,
    index: Int,
    reveal: Reveal?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visual = visualFor(index, reveal)

    val containerColor by animateColorAsState(
        targetValue = when (visual) {
            OptionVisual.CORRECT -> CorrectGreen.copy(alpha = 0.16f)
            OptionVisual.WRONG -> WrongRed.copy(alpha = 0.16f)
            else -> MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(250),
        label = "optionContainer",
    )
    val borderColor by animateColorAsState(
        targetValue = when (visual) {
            OptionVisual.CORRECT -> CorrectGreen
            OptionVisual.WRONG -> WrongRed
            else -> MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(250),
        label = "optionBorder",
    )
    val alpha by animateFloatAsState(
        targetValue = if (visual == OptionVisual.DIMMED) 0.45f else 1f,
        animationSpec = tween(250),
        label = "optionAlpha",
    )
    val scale by animateFloatAsState(
        targetValue = if (visual == OptionVisual.CORRECT) 1.02f else 1f,
        animationSpec = tween(250),
        label = "optionScale",
    )

    Surface(
        onClick = onClick,
        enabled = reveal == null,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .alpha(alpha)
            .scale(scale),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OptionIndexBubble(label = ('A' + index).toString(), visual = visual)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            when (visual) {
                OptionVisual.CORRECT -> Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Correct answer",
                    tint = CorrectGreen,
                    modifier = Modifier.size(22.dp),
                )
                OptionVisual.WRONG -> Icon(
                    imageVector = Icons.Filled.Cancel,
                    contentDescription = "Your incorrect answer",
                    tint = WrongRed,
                    modifier = Modifier.size(22.dp),
                )
                else -> Unit
            }
        }
    }
}

@Composable
private fun OptionIndexBubble(label: String, visual: OptionVisual) {
    val bubbleColor = when (visual) {
        OptionVisual.CORRECT -> CorrectGreen.copy(alpha = 0.25f)
        OptionVisual.WRONG -> WrongRed.copy(alpha = 0.25f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    Surface(shape = CircleShape, color = bubbleColor) {
        Box(
            modifier = Modifier.size(30.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
