package com.yonatan.rapsodogolf.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yonatan.rapsodogolf.ui.theme.LocalThemeController

@Composable
fun ThemeModeToggle(
    modifier: Modifier = Modifier
) {
    val themeController = LocalThemeController.current
    val isDarkMode = themeController.isDark
    val interactionSource = remember { MutableInteractionSource() }

    val containerColor by animateColorAsState(
        targetValue = if (isDarkMode) {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.86f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.96f)
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "themeToggleContainerColor"
    )

    val contentColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "themeToggleContentColor"
    )

    val thumbColor by animateColorAsState(
        targetValue = if (isDarkMode) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "themeToggleThumbColor"
    )

    val thumbContentColor by animateColorAsState(
        targetValue = if (isDarkMode) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.primary
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "themeToggleThumbContentColor"
    )

    Surface(
        modifier = modifier
            .width(124.dp)
            .height(34.dp)
            .clip(RoundedCornerShape(999.dp))
            .semantics {
                role = Role.Switch
                contentDescription = "Theme mode toggle"
                stateDescription = if (isDarkMode) "Dark mode" else "Light mode"
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Switch,
                onClick = themeController::toggleLightDark
            ),
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(999.dp),
        tonalElevation = 2.dp,
        shadowElevation = 0.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            val thumbSize = 24.dp
            val targetThumbOffset = if (isDarkMode) {
                maxWidth - thumbSize
            } else {
                0.dp
            }

            val thumbOffset by animateDpAsState(
                targetValue = targetThumbOffset,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "themeToggleThumbOffset"
            )

            Text(
                text = if (isDarkMode) "Dark Mode" else "Light Mode",
                modifier = Modifier.padding(
                    start = if (isDarkMode) 6.dp else 28.dp,
                    end = if (isDarkMode) 28.dp else 6.dp
                ),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = contentColor
            )

            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = thumbOffset)
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(
                        brush = if (isDarkMode) {
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary
                                )
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(
                                    thumbColor,
                                    Color.White
                                )
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isDarkMode) "☾" else "☀",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                    fontWeight = FontWeight.Black,
                    color = thumbContentColor,
                    maxLines = 1
                )
            }
        }
    }
}