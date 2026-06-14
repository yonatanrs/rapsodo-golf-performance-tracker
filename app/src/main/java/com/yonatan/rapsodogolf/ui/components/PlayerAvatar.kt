package com.yonatan.rapsodogolf.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import coil3.compose.AsyncImage

@Composable
fun PlayerAvatar(
    name: String,
    avatarUrl: String,
    modifier: Modifier = Modifier,
    contentDescription: String = "$name photo",
    contentScale: ContentScale = ContentScale.Crop
) {
    val safeAvatarUrl = avatarUrl.trim().takeIf { it.isNotBlank() }
    var imageFailed by remember(safeAvatarUrl) { mutableStateOf(false) }

    Box(
        modifier = modifier.background(
            brush = Brush.linearGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.secondaryContainer
                )
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        PlayerInitialsPlaceholder(
            name = name,
            modifier = Modifier.fillMaxSize()
        )

        if (safeAvatarUrl != null && !imageFailed) {
            AsyncImage(
                model = safeAvatarUrl,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
                onError = {
                    imageFailed = true
                }
            )
        }
    }
}

@Composable
private fun PlayerInitialsPlaceholder(
    name: String,
    modifier: Modifier = Modifier
) {
    val initials = name
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { word ->
            word.first().uppercaseChar().toString()
        }
        .ifBlank { "P" }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}