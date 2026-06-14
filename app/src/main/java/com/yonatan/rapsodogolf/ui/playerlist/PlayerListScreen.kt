package com.yonatan.rapsodogolf.ui.playerlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yonatan.rapsodogolf.ui.components.EmptyState
import com.yonatan.rapsodogolf.ui.components.PerformanceStrip
import com.yonatan.rapsodogolf.ui.components.PlayerAvatar
import com.yonatan.rapsodogolf.ui.components.RapsodoAppBarLogo
import com.yonatan.rapsodogolf.ui.components.RapsodoImageSlider
import com.yonatan.rapsodogolf.ui.components.StatPill
import com.yonatan.rapsodogolf.ui.components.ThemeModeToggle
import com.yonatan.rapsodogolf.ui.model.PlayerSummaryUi

@Composable
fun PlayerListRoute(
    onPlayerClick: (String) -> Unit,
    viewModel: PlayerListViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    PlayerListScreen(
        uiState = uiState,
        onPlayerClick = onPlayerClick,
        onQueryChange = viewModel::onQueryChange,
        onClubSelected = viewModel::onClubSelected,
        onRefresh = viewModel::refresh,
        onErrorShown = viewModel::clearError
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerListScreen(
    uiState: PlayerListUiState,
    onPlayerClick: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onClubSelected: (String?) -> Unit,
    onRefresh: () -> Unit,
    onErrorShown: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(
        uiState.errorMessage,
        uiState.players.isEmpty()
    ) {
        val message = uiState.errorMessage ?: return@LaunchedEffect

        if (uiState.players.isEmpty()) {
            snackbarHostState.showSnackbar(message = message)
        }

        onErrorShown()
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            LargeTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RapsodoAppBarLogo()

                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Golf Performance",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )

                            HeaderConnectionStatus(
                                isOffline = uiState.isOffline
                            )
                        }
                    }
                },
                actions = {
                    ThemeModeToggle(
                        modifier = Modifier.padding(end = 16.dp)
                    )
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AnimatedVisibility(
                visible = uiState.isRefreshing || uiState.isLoading
            ) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            PlayerSearchAndFilters(
                query = uiState.query,
                clubs = uiState.clubs,
                selectedClub = uiState.selectedClub,
                onQueryChange = onQueryChange,
                onClubSelected = onClubSelected,
                modifier = Modifier.padding(
                    start = 20.dp,
                    top = 12.dp,
                    end = 20.dp,
                    bottom = 14.dp
                )
            )

            RapsodoImageSlider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        bottom = 16.dp
                    )
            )

            when {
                uiState.players.isEmpty() && uiState.isLoading -> {
                    Text(
                        text = "Loading golf performance data...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }

                uiState.players.isEmpty() -> {
                    EmptyState(
                        title = "No players found",
                        message = "Try a different search term or refresh after adding MockAPI data.",
                        actionLabel = "Refresh",
                        onActionClick = onRefresh
                    )
                }

                else -> {
                    PlayerSectionHeader(
                        playerCount = uiState.players.size,
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = onRefresh,
                        modifier = Modifier.padding(
                            start = 20.dp,
                            end = 20.dp,
                            bottom = 12.dp
                        )
                    )

                    PlayerCardsScrollableList(
                        players = uiState.players,
                        onPlayerClick = onPlayerClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderConnectionStatus(
    isOffline: Boolean,
    modifier: Modifier = Modifier
) {
    val badgeText = if (isOffline) "Offline" else "Live"
    val descriptionText = if (isOffline) "Cached locally" else "Range analytics"

    val badgeContainerColor = if (isOffline) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }

    val badgeContentColor = if (isOffline) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        HeaderStatusBadge(
            text = badgeText,
            containerColor = badgeContainerColor,
            contentColor = badgeContentColor
        )

        Text(
            text = descriptionText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HeaderStatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 3.dp
            ),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PlayerSearchAndFilters(
    query: String,
    clubs: List<String>,
    selectedClub: String?,
    onQueryChange: (String) -> Unit,
    onClubSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = {
                Text(text = "Search by player, country, or club")
            },
            shape = RoundedCornerShape(18.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedClub == null,
                    onClick = { onClubSelected(null) },
                    label = {
                        Text(text = "All clubs")
                    }
                )
            }

            items(
                items = clubs,
                key = { club -> club }
            ) { club ->
                FilterChip(
                    selected = selectedClub == club,
                    onClick = {
                        onClubSelected(
                            if (selectedClub == club) null else club
                        )
                    },
                    label = {
                        Text(text = club)
                    }
                )
            }
        }
    }
}

@Composable
private fun PlayerSectionHeader(
    playerCount: Int,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "Players ($playerCount)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Tap a player to inspect shot history",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Button(
            onClick = onRefresh,
            enabled = !isRefreshing
        ) {
            Text(
                text = if (isRefreshing) "Syncing" else "Sync"
            )
        }
    }
}

@Composable
private fun PlayerCardsScrollableList(
    players: List<PlayerSummaryUi>,
    onPlayerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = 20.dp,
            top = 0.dp,
            end = 20.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(
            items = players,
            key = { player -> player.id }
        ) { player ->
            PlayerCard(
                player = player,
                onClick = { onPlayerClick(player.id) }
            )
        }
    }
}

@Composable
private fun PlayerCard(
    player: PlayerSummaryUi,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlayerAvatar(
                    name = player.name,
                    avatarUrl = player.avatarUrl,
                    modifier = Modifier
                        .size(82.dp)
                        .clip(RoundedCornerShape(24.dp))
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = player.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    PlayerLocationMeta(
                        country = player.country,
                        homeCourse = player.homeCourse
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = {},
                            label = {
                                Text(text = player.club)
                            }
                        )

                        AssistChip(
                            onClick = {},
                            label = {
                                Text(text = player.handicap)
                            }
                        )
                    }
                }
            }

            PerformanceStrip()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatPill(
                    label = "Avg speed",
                    value = player.averageBallSpeed,
                    modifier = Modifier.weight(1f)
                )

                StatPill(
                    label = "Carry",
                    value = player.averageCarryDistance,
                    modifier = Modifier.weight(1f)
                )

                StatPill(
                    label = "Spin",
                    value = player.averageSpinRate,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PlayerLocationMeta(
    country: String,
    homeCourse: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier.weight(0.8f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = "Country",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = country,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            modifier = Modifier.weight(1.3f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = "Home course",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = homeCourse,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}