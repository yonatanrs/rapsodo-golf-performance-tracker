package com.yonatan.rapsodogolf.data.mapper

import com.yonatan.rapsodogolf.data.local.entity.PlayerEntity
import com.yonatan.rapsodogolf.data.local.entity.PlayerWithShotsEntity
import com.yonatan.rapsodogolf.data.local.entity.ShotEntity
import com.yonatan.rapsodogolf.data.remote.dto.PlayerDto
import com.yonatan.rapsodogolf.data.remote.dto.ShotDto
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class GolfMappersTest {

    @Test
    fun `player dto maps into sanitized player entity`() {
        val dto = PlayerDto(
            id = "p1",
            name = "  Ryan Tan Wei Jie  ",
            avatarUrl = "  https://example.com/avatar.png  ",
            club = "  pga driver  ",
            handicap = 4,
            country = "  Singapore  ",
            homeCourse = "  Sentosa Golf Club  ",
            updatedAt = 12345L
        )

        val entity = dto.toEntity()

        assertEquals("p1", entity.id)
        assertEquals("Ryan Tan Wei Jie", entity.name)
        assertEquals("https://example.com/avatar.png", entity.avatarUrl)
        assertEquals("PGA Driver", entity.club)
        assertEquals(4, entity.handicap)
        assertEquals("Singapore", entity.country)
        assertEquals("Sentosa Golf Club", entity.homeCourse)
        assertEquals(12345L, entity.updatedAt)
    }

    @Test
    fun `shot dto maps submitted MockAPI fields into shot entity`() {
        val shotDate = "2026-06-01T09:30:00Z"
        val dto = ShotDto(
            id = "s1",
            playerId = "p1",
            club = " driver ",
            ballSpeed = 166.4,
            launchAngle = 12.8,
            carryDistance = 284.0,
            spinRate = 2450,
            smashFactor = 1.48,
            shotDate = shotDate
        )

        val entity = dto.toEntity()

        assertEquals("s1", entity.id)
        assertEquals("p1", entity.playerId)
        assertEquals("Driver", entity.clubType)
        assertEquals(166.4, entity.ballSpeedMph, 0.01)
        assertEquals(12.8, entity.launchAngleDeg, 0.01)
        assertEquals(284.0, entity.carryDistanceYards, 0.01)
        assertEquals(2450, entity.spinRateRpm)
        assertEquals(1.48, entity.smashFactor, 0.01)
        assertEquals("Power drive", entity.shotShape)
        assertEquals(Instant.parse(shotDate).toEpochMilli(), entity.recordedAt)
    }

    @Test
    fun `shot dto normalizes multi word club names`() {
        val dto = shotDto(
            id = "s1",
            club = "  fairway   wood  ",
            ballSpeed = 148.0,
            carryDistance = 246.0
        )

        val entity = dto.toEntity()

        assertEquals("Fairway Wood", entity.clubType)
        assertEquals("Long carry", entity.shotShape)
    }

    @Test
    fun `invalid shot date maps into safe zero timestamp`() {
        val dto = shotDto(
            id = "s1",
            club = "Wedge",
            ballSpeed = 92.0,
            launchAngle = 31.0,
            carryDistance = 92.0,
            spinRate = 9200,
            smashFactor = 1.12,
            shotDate = "invalid-date"
        )

        val entity = dto.toEntity()

        assertEquals(0L, entity.recordedAt)
        assertEquals("High-spin wedge", entity.shotShape)
    }

    @Test
    fun `driver with high ball speed maps to power drive profile`() {
        val entity = shotDto(
            id = "s1",
            club = " driver ",
            ballSpeed = 166.4
        ).toEntity()

        assertEquals("Driver", entity.clubType)
        assertEquals("Power drive", entity.shotShape)
    }

    @Test
    fun `wood with long carry maps to long carry profile`() {
        val entity = shotDto(
            id = "s1",
            club = "3 wood",
            carryDistance = 245.0
        ).toEntity()

        assertEquals("3 Wood", entity.clubType)
        assertEquals("Long carry", entity.shotShape)
    }

    @Test
    fun `hybrid club maps to controlled hybrid profile`() {
        val entity = shotDto(
            id = "s1",
            club = "hybrid"
        ).toEntity()

        assertEquals("Hybrid", entity.clubType)
        assertEquals("Controlled hybrid", entity.shotShape)
    }

    @Test
    fun `wedge with high spin maps to high spin wedge profile`() {
        val entity = shotDto(
            id = "s1",
            club = "sand wedge",
            spinRate = 9300
        ).toEntity()

        assertEquals("Sand Wedge", entity.clubType)
        assertEquals("High-spin wedge", entity.shotShape)
    }

    @Test
    fun `iron with high launch maps to precision iron profile`() {
        val entity = shotDto(
            id = "s1",
            club = "7 iron",
            launchAngle = 19.5
        ).toEntity()

        assertEquals("7 Iron", entity.clubType)
        assertEquals("Precision iron", entity.shotShape)
    }

    @Test
    fun `unknown profile maps to balanced strike fallback`() {
        val entity = shotDto(
            id = "s1",
            club = "Putter",
            ballSpeed = 12.0,
            launchAngle = 1.0,
            carryDistance = 4.0,
            spinRate = 200
        ).toEntity()

        assertEquals("Putter", entity.clubType)
        assertEquals("Balanced strike", entity.shotShape)
    }

    @Test
    fun `player with shots maps into summary with average metrics`() {
        val player = playerEntity()
        val shots = listOf(
            shotEntity(id = "s1", carry = 250.0, speed = 150.0, launch = 12.0, spin = 2400, recordedAt = 1000L),
            shotEntity(id = "s2", carry = 270.0, speed = 160.0, launch = 14.0, spin = 2600, recordedAt = 2000L)
        )

        val summary = PlayerWithShotsEntity(
            player = player,
            shots = shots
        ).toSummary()

        assertEquals("p1", summary.id)
        assertEquals("Ryan Tan Wei Jie", summary.name)
        assertEquals("Driver", summary.club)
        assertEquals(2, summary.shotCount)
        assertEquals(155.0, summary.averageBallSpeedMph, 0.01)
        assertEquals(260.0, summary.averageCarryDistanceYards, 0.01)
        assertEquals(13.0, summary.averageLaunchAngleDeg, 0.01)
        assertEquals(2500, summary.averageSpinRateRpm)
    }

    @Test
    fun `player with shots maps into detail with sorted shots and derived metrics`() {
        val player = playerEntity()
        val shots = listOf(
            shotEntity(id = "s1", carry = 250.0, speed = 151.0, shape = "Power drive", recordedAt = 1000L),
            shotEntity(id = "s2", carry = 284.0, speed = 166.4, shape = "Power drive", recordedAt = 3000L),
            shotEntity(id = "s3", carry = 270.0, speed = 160.0, shape = "Precision iron", recordedAt = 2000L)
        )

        val detail = PlayerWithShotsEntity(
            player = player,
            shots = shots
        ).toDetail()

        assertEquals("p1", detail.summary.id)
        assertEquals(3, detail.summary.shotCount)
        assertEquals(284.0, detail.bestCarryDistanceYards, 0.01)
        assertEquals(166.4, detail.fastestBallSpeedMph, 0.01)
        assertEquals("Power drive", detail.dominantShotShape)
        assertEquals(listOf("s2", "s3", "s1"), detail.shots.map { shot -> shot.id })
    }

    private fun playerEntity(): PlayerEntity = PlayerEntity(
        id = "p1",
        name = "Ryan Tan Wei Jie",
        club = "Driver",
        handicap = 4,
        country = "Singapore",
        homeCourse = "Sentosa Golf Club",
        avatarUrl = "https://example.com/avatar.png",
        updatedAt = 1000L
    )

    private fun shotDto(
        id: String,
        playerId: String = "p1",
        club: String = "Driver",
        ballSpeed: Double = 150.0,
        launchAngle: Double = 13.0,
        carryDistance: Double = 250.0,
        spinRate: Int = 2500,
        smashFactor: Double = 1.48,
        shotDate: String = "2026-06-01T09:30:00Z"
    ): ShotDto = ShotDto(
        id = id,
        playerId = playerId,
        club = club,
        ballSpeed = ballSpeed,
        launchAngle = launchAngle,
        carryDistance = carryDistance,
        spinRate = spinRate,
        smashFactor = smashFactor,
        shotDate = shotDate
    )

    private fun shotEntity(
        id: String,
        carry: Double,
        speed: Double,
        launch: Double = 13.0,
        spin: Int = 2500,
        shape: String = "Power drive",
        recordedAt: Long
    ): ShotEntity = ShotEntity(
        id = id,
        playerId = "p1",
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