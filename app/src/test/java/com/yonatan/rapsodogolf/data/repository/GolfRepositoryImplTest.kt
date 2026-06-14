package com.yonatan.rapsodogolf.data.repository

import com.yonatan.rapsodogolf.core.DispatcherProvider
import com.yonatan.rapsodogolf.core.SyncResult
import com.yonatan.rapsodogolf.data.local.dao.GolfDao
import com.yonatan.rapsodogolf.data.local.entity.PlayerEntity
import com.yonatan.rapsodogolf.data.local.entity.PlayerWithShotsEntity
import com.yonatan.rapsodogolf.data.local.entity.ShotEntity
import com.yonatan.rapsodogolf.data.remote.GolfApiService
import com.yonatan.rapsodogolf.data.remote.dto.PlayerDto
import com.yonatan.rapsodogolf.data.remote.dto.ShotDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class GolfRepositoryImplTest {

    private val testDispatcher = StandardTestDispatcher()
    private val dispatcherProvider = TestDispatcherProvider(testDispatcher)

    @Test
    fun `refresh stores players and only shots that belong to submitted players`() = runTest(testDispatcher) {
        val api = FakeGolfApiService(
            playersResponse = listOf(
                playerDto(id = "p1", name = "Ryan Tan"),
                playerDto(id = "p2", name = "Aisyah Rahman")
            ),
            shotsResponse = listOf(
                shotDto(id = "s1", playerId = "p1"),
                shotDto(id = "orphan", playerId = "missing-player")
            )
        )
        val dao = FakeGolfDao()
        val repository = repository(api = api, dao = dao)

        val result = repository.refresh()

        assertEquals(SyncResult.Success, result)
        assertEquals(1, api.getPlayersCallCount)
        assertEquals(1, api.getShotsCallCount)
        assertEquals(1, dao.replaceAllCallCount)
        assertEquals(listOf("p1", "p2"), dao.players.value.map { player -> player.id })
        assertEquals(listOf("s1"), dao.shots.value.map { shot -> shot.id })
    }

    @Test
    fun `refresh replaces stale cache with latest remote snapshot`() = runTest(testDispatcher) {
        val dao = FakeGolfDao().apply {
            replaceAll(
                players = listOf(playerEntity(id = "old-player", name = "Old Player")),
                shots = listOf(shotEntity(id = "old-shot", playerId = "old-player"))
            )
            replaceAllCallCount = 0
        }
        val api = FakeGolfApiService(
            playersResponse = listOf(playerDto(id = "p1", name = "Ryan Tan")),
            shotsResponse = listOf(shotDto(id = "s1", playerId = "p1"))
        )
        val repository = repository(api = api, dao = dao)

        val result = repository.refresh()

        assertEquals(SyncResult.Success, result)
        assertEquals(1, dao.replaceAllCallCount)
        assertEquals(listOf("p1"), dao.players.value.map { player -> player.id })
        assertEquals(listOf("s1"), dao.shots.value.map { shot -> shot.id })
    }

    @Test
    fun `refresh failure from players endpoint returns friendly message and keeps cached data`() =
        runTest(testDispatcher) {
            val api = FakeGolfApiService(
                playersFailure = UnknownHostException("No address associated with hostname")
            )
            val dao = FakeGolfDao().apply {
                replaceAll(
                    players = listOf(playerEntity(id = "cached-player")),
                    shots = listOf(shotEntity(id = "cached-shot", playerId = "cached-player"))
                )
                replaceAllCallCount = 0
            }
            val repository = repository(api = api, dao = dao)

            val result = repository.refresh()

            assertTrue(result is SyncResult.Failure)
            assertEquals(
                "You are offline or the remote service cannot be reached.",
                (result as SyncResult.Failure).message
            )
            assertEquals(1, api.getPlayersCallCount)
            assertEquals(0, api.getShotsCallCount)
            assertEquals(0, dao.replaceAllCallCount)
            assertEquals(listOf("cached-player"), dao.players.value.map { player -> player.id })
            assertEquals(listOf("cached-shot"), dao.shots.value.map { shot -> shot.id })
        }

    @Test
    fun `refresh failure from shots endpoint returns timeout message and keeps cached data`() =
        runTest(testDispatcher) {
            val api = FakeGolfApiService(
                playersResponse = listOf(playerDto(id = "p1")),
                shotsFailure = SocketTimeoutException("timeout")
            )
            val dao = FakeGolfDao().apply {
                replaceAll(
                    players = listOf(playerEntity(id = "cached-player")),
                    shots = listOf(shotEntity(id = "cached-shot", playerId = "cached-player"))
                )
                replaceAllCallCount = 0
            }
            val repository = repository(api = api, dao = dao)

            val result = repository.refresh()

            assertTrue(result is SyncResult.Failure)
            assertEquals(
                "Connection timed out. Please try again.",
                (result as SyncResult.Failure).message
            )
            assertEquals(1, api.getPlayersCallCount)
            assertEquals(1, api.getShotsCallCount)
            assertEquals(0, dao.replaceAllCallCount)
            assertEquals(listOf("cached-player"), dao.players.value.map { player -> player.id })
            assertEquals(listOf("cached-shot"), dao.shots.value.map { shot -> shot.id })
        }

    @Test
    fun `observe players maps cached entities into domain summaries`() = runTest(testDispatcher) {
        val dao = FakeGolfDao().apply {
            replaceAll(
                players = listOf(playerEntity(id = "p1", name = "Ryan Tan")),
                shots = listOf(
                    shotEntity(id = "s1", playerId = "p1", carry = 250.0, speed = 151.0),
                    shotEntity(id = "s2", playerId = "p1", carry = 270.0, speed = 159.0)
                )
            )
        }
        val repository = repository(dao = dao)

        val summaries = repository.observePlayers(query = "", club = null).first()

        assertEquals(1, summaries.size)
        assertEquals("p1", summaries.first().id)
        assertEquals("Ryan Tan", summaries.first().name)
        assertEquals(2, summaries.first().shotCount)
        assertEquals(155.0, summaries.first().averageBallSpeedMph, 0.01)
        assertEquals(260.0, summaries.first().averageCarryDistanceYards, 0.01)
    }

    @Test
    fun `observe players filters by player name club country and home course`() = runTest(testDispatcher) {
        val dao = FakeGolfDao().apply {
            replaceAll(
                players = listOf(
                    playerEntity(
                        id = "p1",
                        name = "Ryan Tan",
                        club = "Driver",
                        country = "Singapore",
                        homeCourse = "Sentosa Golf Club"
                    ),
                    playerEntity(
                        id = "p2",
                        name = "Aisyah Rahman",
                        club = "Iron",
                        country = "Malaysia",
                        homeCourse = "Keppel Club"
                    )
                ),
                shots = listOf(
                    shotEntity(id = "s1", playerId = "p1"),
                    shotEntity(id = "s2", playerId = "p2")
                )
            )
        }
        val repository = repository(dao = dao)

        val byName = repository.observePlayers(query = "ryan", club = null).first()
        val byClub = repository.observePlayers(query = "iron", club = null).first()
        val byCountry = repository.observePlayers(query = "malaysia", club = null).first()
        val byHomeCourse = repository.observePlayers(query = "keppel", club = null).first()

        assertEquals(listOf("p1"), byName.map { player -> player.id })
        assertEquals(listOf("p2"), byClub.map { player -> player.id })
        assertEquals(listOf("p2"), byCountry.map { player -> player.id })
        assertEquals(listOf("p2"), byHomeCourse.map { player -> player.id })
    }

    @Test
    fun `observe players filters by selected club`() = runTest(testDispatcher) {
        val dao = FakeGolfDao().apply {
            replaceAll(
                players = listOf(
                    playerEntity(id = "p1", name = "Ryan Tan", club = "Driver"),
                    playerEntity(id = "p2", name = "Aisyah Rahman", club = "Iron"),
                    playerEntity(id = "p3", name = "Daniel Lim", club = "Driver")
                ),
                shots = emptyList()
            )
        }
        val repository = repository(dao = dao)

        val summaries = repository.observePlayers(query = "", club = "Driver").first()

        assertEquals(listOf("p3", "p1"), summaries.map { player -> player.id })
    }

    @Test
    fun `observe player detail returns selected player with sorted shots and derived metrics`() =
        runTest(testDispatcher) {
            val dao = FakeGolfDao().apply {
                replaceAll(
                    players = listOf(playerEntity(id = "p1", name = "Ryan Tan")),
                    shots = listOf(
                        shotEntity(id = "s1", playerId = "p1", carry = 250.0, speed = 151.0, recordedAt = 1000L),
                        shotEntity(id = "s2", playerId = "p1", carry = 284.0, speed = 166.4, recordedAt = 3000L),
                        shotEntity(id = "s3", playerId = "p1", carry = 270.0, speed = 160.0, recordedAt = 2000L)
                    )
                )
            }
            val repository = repository(dao = dao)

            val detail = repository.observePlayerDetail(playerId = "p1").first()

            assertEquals("p1", detail?.summary?.id)
            assertEquals(3, detail?.summary?.shotCount)
            assertEquals(284.0, detail?.bestCarryDistanceYards ?: 0.0, 0.01)
            assertEquals(166.4, detail?.fastestBallSpeedMph ?: 0.0, 0.01)
            assertEquals(listOf("s2", "s3", "s1"), detail?.shots?.map { shot -> shot.id })
        }

    @Test
    fun `observe player detail returns null when selected player is missing`() = runTest(testDispatcher) {
        val dao = FakeGolfDao().apply {
            replaceAll(
                players = listOf(playerEntity(id = "p1")),
                shots = listOf(shotEntity(id = "s1", playerId = "p1"))
            )
        }
        val repository = repository(dao = dao)

        val detail = repository.observePlayerDetail(playerId = "missing-player").first()

        assertNull(detail)
    }

    @Test
    fun `observe club filters returns sorted distinct non blank clubs`() = runTest(testDispatcher) {
        val dao = FakeGolfDao().apply {
            replaceAll(
                players = listOf(
                    playerEntity(id = "p1", club = "Driver"),
                    playerEntity(id = "p2", club = "Iron"),
                    playerEntity(id = "p3", club = "Driver"),
                    playerEntity(id = "p4", club = "")
                ),
                shots = emptyList()
            )
        }
        val repository = repository(dao = dao)

        val clubs = repository.observeClubFilters().first()

        assertEquals(listOf("Driver", "Iron"), clubs)
    }

    private fun repository(
        api: GolfApiService = FakeGolfApiService(),
        dao: GolfDao = FakeGolfDao()
    ): GolfRepositoryImpl = GolfRepositoryImpl(
        apiService = api,
        golfDao = dao,
        dispatcherProvider = dispatcherProvider
    )

    private class TestDispatcherProvider(
        private val dispatcher: TestDispatcher
    ) : DispatcherProvider {
        override val io: CoroutineDispatcher = dispatcher
        override val default: CoroutineDispatcher = dispatcher
        override val main: CoroutineDispatcher = dispatcher
    }

    private class FakeGolfApiService(
        private val playersResponse: List<PlayerDto> = emptyList(),
        private val shotsResponse: List<ShotDto> = emptyList(),
        private val playersFailure: Throwable? = null,
        private val shotsFailure: Throwable? = null
    ) : GolfApiService {

        var getPlayersCallCount: Int = 0
            private set

        var getShotsCallCount: Int = 0
            private set

        override suspend fun getPlayers(): List<PlayerDto> {
            getPlayersCallCount++
            playersFailure?.let { throwable -> throw throwable }
            return playersResponse
        }

        override suspend fun getShots(): List<ShotDto> {
            getShotsCallCount++
            shotsFailure?.let { throwable -> throw throwable }
            return shotsResponse
        }
    }

    private class FakeGolfDao : GolfDao {
        val players = MutableStateFlow<List<PlayerEntity>>(emptyList())
        val shots = MutableStateFlow<List<ShotEntity>>(emptyList())

        var replaceAllCallCount: Int = 0

        override fun observePlayers(query: String?, club: String?): Flow<List<PlayerWithShotsEntity>> =
            combine(players, shots) { currentPlayers, currentShots ->
                currentPlayers
                    .filter { player -> query.isNullOrBlank() || player.matchesQuery(query) }
                    .filter { player -> club.isNullOrBlank() || player.club == club }
                    .sortedBy { player -> player.name }
                    .map { player ->
                        PlayerWithShotsEntity(
                            player = player,
                            shots = currentShots.filter { shot -> shot.playerId == player.id }
                        )
                    }
            }

        override fun observePlayer(playerId: String): Flow<PlayerWithShotsEntity?> =
            combine(players, shots) { currentPlayers, currentShots ->
                currentPlayers.firstOrNull { player -> player.id == playerId }?.let { player ->
                    PlayerWithShotsEntity(
                        player = player,
                        shots = currentShots.filter { shot -> shot.playerId == player.id }
                    )
                }
            }

        override fun observeClubs(): Flow<List<String>> = players.map { currentPlayers ->
            currentPlayers
                .map { player -> player.club }
                .filter { club -> club.isNotBlank() }
                .distinct()
                .sorted()
        }

        override suspend fun upsertPlayers(players: List<PlayerEntity>) {
            this.players.value = (this.players.value + players)
                .associateBy { player -> player.id }
                .values
                .toList()
        }

        override suspend fun upsertShots(shots: List<ShotEntity>) {
            this.shots.value = (this.shots.value + shots)
                .associateBy { shot -> shot.id }
                .values
                .toList()
        }

        override suspend fun clearShots() {
            shots.value = emptyList()
        }

        override suspend fun clearPlayers() {
            players.value = emptyList()
        }

        override suspend fun replaceAll(players: List<PlayerEntity>, shots: List<ShotEntity>) {
            replaceAllCallCount++
            this.players.value = players
            this.shots.value = shots
        }

        private fun PlayerEntity.matchesQuery(query: String): Boolean {
            val normalizedQuery = query.trim().lowercase(Locale.US)

            return name.lowercase(Locale.US).contains(normalizedQuery) ||
                    club.lowercase(Locale.US).contains(normalizedQuery) ||
                    country.lowercase(Locale.US).contains(normalizedQuery) ||
                    homeCourse.lowercase(Locale.US).contains(normalizedQuery)
        }
    }

    private fun playerDto(
        id: String,
        name: String = "Player",
        club: String = "Driver",
        country: String = "Singapore",
        homeCourse: String = "Sentosa Golf Club"
    ): PlayerDto = PlayerDto(
        id = id,
        name = name,
        avatarUrl = "https://example.com/$id.png",
        club = club,
        handicap = 4,
        country = country,
        homeCourse = homeCourse,
        updatedAt = 1000L
    )

    private fun shotDto(
        id: String,
        playerId: String,
        club: String = "Driver",
        ballSpeed: Double = 166.4,
        launchAngle: Double = 12.8,
        carryDistance: Double = 284.0,
        spinRate: Int = 2450,
        smashFactor: Double = 1.48
    ): ShotDto = ShotDto(
        id = id,
        playerId = playerId,
        club = club,
        ballSpeed = ballSpeed,
        launchAngle = launchAngle,
        carryDistance = carryDistance,
        spinRate = spinRate,
        smashFactor = smashFactor,
        shotDate = "2026-06-01T09:30:00Z"
    )

    private fun playerEntity(
        id: String,
        name: String = "Cached Player",
        club: String = "Driver",
        country: String = "Singapore",
        homeCourse: String = "Sentosa Golf Club"
    ): PlayerEntity = PlayerEntity(
        id = id,
        name = name,
        club = club,
        handicap = 4,
        country = country,
        homeCourse = homeCourse,
        avatarUrl = "https://example.com/$id.png",
        updatedAt = 1000L
    )

    private fun shotEntity(
        id: String,
        playerId: String,
        carry: Double = 250.0,
        speed: Double = 150.0,
        launch: Double = 13.0,
        spin: Int = 2500,
        shape: String = "Power drive",
        recordedAt: Long = 1000L
    ): ShotEntity = ShotEntity(
        id = id,
        playerId = playerId,
        ballSpeedMph = speed,
        launchAngleDeg = launch,
        carryDistanceYards = carry,
        clubType = "Driver",
        spinRateRpm = spin,
        smashFactor = 1.48,
        shotShape = shape,
        recordedAt = recordedAt
    )
}