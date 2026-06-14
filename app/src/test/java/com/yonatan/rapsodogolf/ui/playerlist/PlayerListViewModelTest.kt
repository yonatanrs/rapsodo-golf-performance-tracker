package com.yonatan.rapsodogolf.ui.playerlist

import com.yonatan.rapsodogolf.core.SyncResult
import com.yonatan.rapsodogolf.core.network.NetworkMonitor
import com.yonatan.rapsodogolf.domain.model.PlayerDetail
import com.yonatan.rapsodogolf.domain.model.PlayerSummary
import com.yonatan.rapsodogolf.domain.repository.GolfRepository
import com.yonatan.rapsodogolf.domain.usecase.ObserveClubFiltersUseCase
import com.yonatan.rapsodogolf.domain.usecase.ObservePlayersUseCase
import com.yonatan.rapsodogolf.domain.usecase.RefreshGolfDataUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `connectivity drop updates header status to offline while cached data stays visible`() = runTest(testDispatcher) {
        val repository = FakeGolfRepository(
            initialPlayers = listOf(playerSummary(id = "p1", name = "Ryan Tan")),
            refreshResult = SyncResult.Success
        )
        val networkMonitor = FakeNetworkMonitor(initialOnline = true)
        val viewModel = createViewModel(repository, networkMonitor)

        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isOffline)
        assertEquals(1, viewModel.uiState.value.players.size)

        networkMonitor.setOnline(false)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isOffline)
        assertEquals(1, viewModel.uiState.value.players.size)
    }

    @Test
    fun `connectivity restore updates header status to live and triggers silent refresh`() = runTest(testDispatcher) {
        val repository = FakeGolfRepository(
            initialPlayers = listOf(playerSummary(id = "p1", name = "Ryan Tan")),
            refreshResult = SyncResult.Success
        )
        val networkMonitor = FakeNetworkMonitor(initialOnline = false)
        val viewModel = createViewModel(repository, networkMonitor)

        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isOffline)
        val refreshCountBeforeRestore = repository.refreshCount

        networkMonitor.setOnline(true)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isOffline)
        assertTrue(repository.refreshCount > refreshCountBeforeRestore)
    }

    @Test
    fun `refresh failure does not show error when cached players already exist`() = runTest(testDispatcher) {
        val repository = FakeGolfRepository(
            initialPlayers = listOf(playerSummary(id = "p1", name = "Ryan Tan")),
            refreshResult = SyncResult.Failure("Network connection failed. Please check your internet connection.")
        )
        val viewModel = createViewModel(repository, FakeNetworkMonitor(initialOnline = true))

        advanceUntilIdle()
        viewModel.refresh()
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.players.size)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `refresh failure shows error when no cached players are available`() = runTest(testDispatcher) {
        val repository = FakeGolfRepository(
            initialPlayers = emptyList(),
            refreshResult = SyncResult.Failure("You are offline or the remote service cannot be reached.")
        )
        val viewModel = createViewModel(repository, FakeNetworkMonitor(initialOnline = false))

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.players.isEmpty())
        assertEquals(
            "You are offline or the remote service cannot be reached.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `query and club selection update player list state`() = runTest(testDispatcher) {
        val repository = FakeGolfRepository(
            initialPlayers = listOf(
                playerSummary(id = "p1", name = "Ryan Tan", club = "Driver"),
                playerSummary(id = "p2", name = "Aisyah Rahman", club = "Wedge")
            ),
            refreshResult = SyncResult.Success
        )
        val viewModel = createViewModel(repository, FakeNetworkMonitor(initialOnline = true))

        advanceUntilIdle()
        viewModel.onQueryChange("aisyah")
        advanceUntilIdle()

        assertEquals("aisyah", viewModel.uiState.value.query)
        assertEquals(listOf("Aisyah Rahman"), viewModel.uiState.value.players.map { it.name })

        viewModel.onClubSelected("Wedge")
        advanceUntilIdle()

        assertEquals("Wedge", viewModel.uiState.value.selectedClub)
        assertEquals(listOf("Aisyah Rahman"), viewModel.uiState.value.players.map { it.name })
    }

    private fun createViewModel(
        repository: FakeGolfRepository,
        networkMonitor: FakeNetworkMonitor
    ): PlayerListViewModel = PlayerListViewModel(
        observePlayersUseCase = ObservePlayersUseCase(repository),
        observeClubFiltersUseCase = ObserveClubFiltersUseCase(repository),
        refreshGolfDataUseCase = RefreshGolfDataUseCase(repository),
        networkMonitor = networkMonitor
    )

    private class FakeNetworkMonitor(
        initialOnline: Boolean
    ) : NetworkMonitor {
        private val onlineState = MutableStateFlow(initialOnline)
        override val isOnline: Flow<Boolean> = onlineState

        fun setOnline(isOnline: Boolean) {
            onlineState.value = isOnline
        }
    }

    private class FakeGolfRepository(
        initialPlayers: List<PlayerSummary>,
        private val refreshResult: SyncResult
    ) : GolfRepository {
        private val players = MutableStateFlow(initialPlayers)
        var refreshCount: Int = 0
            private set

        override fun observePlayers(query: String, club: String?): Flow<List<PlayerSummary>> =
            players.map { currentPlayers ->
                currentPlayers
                    .filter { player -> query.isBlank() || player.matchesQuery(query) }
                    .filter { player -> club.isNullOrBlank() || player.club == club }
            }

        override fun observePlayerDetail(playerId: String): Flow<PlayerDetail?> =
            MutableStateFlow<PlayerDetail?>(null)

        override fun observeClubFilters(): Flow<List<String>> = players.map { currentPlayers ->
            currentPlayers.map { it.club }.distinct().sorted()
        }

        override suspend fun refresh(): SyncResult {
            refreshCount += 1
            return refreshResult
        }

        private fun PlayerSummary.matchesQuery(query: String): Boolean {
            val normalizedQuery = query.trim().lowercase()
            return name.lowercase().contains(normalizedQuery) ||
                club.lowercase().contains(normalizedQuery) ||
                country.lowercase().contains(normalizedQuery) ||
                homeCourse.lowercase().contains(normalizedQuery)
        }
    }

    private fun playerSummary(
        id: String,
        name: String,
        club: String = "Driver"
    ): PlayerSummary = PlayerSummary(
        id = id,
        name = name,
        club = club,
        handicap = 4,
        country = "Singapore",
        homeCourse = "Sentosa Golf Club",
        avatarUrl = "https://example.com/$id.png",
        shotCount = 3,
        averageBallSpeedMph = 155.0,
        averageCarryDistanceYards = 260.0,
        averageLaunchAngleDeg = 13.0,
        averageSpinRateRpm = 2500
    )
}
