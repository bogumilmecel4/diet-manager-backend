package services

import data.model.body.BodyMeasurements
import data.model.body.BodyMeasurementsResponse
import data.model.body.NewBodyMeasurementsRequest
import data.repository.BodyMeasurementsRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BodyMeasurementsServiceTest {

    private val bodyMeasurementsRepository = mockk<BodyMeasurementsRepository>()
    private val bodyMeasurementsService = BodyMeasurementsService(bodyMeasurementsRepository)

    @Test
    fun `should create body measurements successfully`() {
        val userId = "user123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val request = NewBodyMeasurementsRequest(
            waist = 80.67f,
            chest = 100.34f,
            hips = 90.89f,
            arms = 30.12f,
            thighs = 55.78f,
            date = today
        )

        val expectedBodyMeasurements = BodyMeasurements(
            id = "measurement123",
            userId = userId,
            waist = 80.7f,
            chest = 100.3f,
            hips = 90.9f,
            arms = 30.1f,
            thighs = 55.8f,
            date = today,
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        )

        every { bodyMeasurementsRepository.existsByUserIdAndDate(userId, today.toString()) } returns false
        every { bodyMeasurementsRepository.createBodyMeasurements(any()) } returns expectedBodyMeasurements

        val result = bodyMeasurementsService.createBodyMeasurements(userId, request)

        assertEquals(expectedBodyMeasurements, result)
        verify { bodyMeasurementsRepository.existsByUserIdAndDate(userId, today.toString()) }
        verify { bodyMeasurementsRepository.createBodyMeasurements(any()) }
    }

    @Test
    fun `should throw error when body measurements already exists for date`() {
        val userId = "user123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val request = NewBodyMeasurementsRequest(
            waist = 80f,
            chest = 100f,
            hips = 90f,
            arms = 30f,
            thighs = 55f,
            date = today
        )

        every { bodyMeasurementsRepository.existsByUserIdAndDate(userId, today.toString()) } returns true

        assertFailsWith<IllegalArgumentException> {
            bodyMeasurementsService.createBodyMeasurements(userId, request)
        }

        verify { bodyMeasurementsRepository.existsByUserIdAndDate(userId, today.toString()) }
        verify(exactly = 0) { bodyMeasurementsRepository.createBodyMeasurements(any()) }
    }

    @Test
    fun `should throw error when date is in future`() {
        val userId = "user123"
        val futureDate = Clock.System.todayIn(TimeZone.currentSystemDefault()).plus(1, kotlinx.datetime.DateTimeUnit.DAY)
        val request = NewBodyMeasurementsRequest(
            waist = 80f,
            chest = 100f,
            hips = 90f,
            arms = 30f,
            thighs = 55f,
            date = futureDate
        )

        assertFailsWith<IllegalArgumentException> {
            bodyMeasurementsService.createBodyMeasurements(userId, request)
        }

        verify(exactly = 0) { bodyMeasurementsRepository.existsByUserIdAndDate(any(), any()) }
    }

    @Test
    fun `should throw error when waist is negative`() {
        val userId = "user123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val request = NewBodyMeasurementsRequest(
            waist = -10f,
            chest = 100f,
            hips = 90f,
            arms = 30f,
            thighs = 55f,
            date = today
        )

        assertFailsWith<IllegalArgumentException> {
            bodyMeasurementsService.createBodyMeasurements(userId, request)
        }

        verify(exactly = 0) { bodyMeasurementsRepository.existsByUserIdAndDate(any(), any()) }
    }

    @Test
    fun `should throw error when chest is negative`() {
        val userId = "user123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val request = NewBodyMeasurementsRequest(
            waist = 80f,
            chest = -10f,
            hips = 90f,
            arms = 30f,
            thighs = 55f,
            date = today
        )

        assertFailsWith<IllegalArgumentException> {
            bodyMeasurementsService.createBodyMeasurements(userId, request)
        }

        verify(exactly = 0) { bodyMeasurementsRepository.existsByUserIdAndDate(any(), any()) }
    }

    @Test
    fun `should throw error when hips is negative`() {
        val userId = "user123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val request = NewBodyMeasurementsRequest(
            waist = 80f,
            chest = 100f,
            hips = -10f,
            arms = 30f,
            thighs = 55f,
            date = today
        )

        assertFailsWith<IllegalArgumentException> {
            bodyMeasurementsService.createBodyMeasurements(userId, request)
        }

        verify(exactly = 0) { bodyMeasurementsRepository.existsByUserIdAndDate(any(), any()) }
    }

    @Test
    fun `should throw error when arms is negative`() {
        val userId = "user123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val request = NewBodyMeasurementsRequest(
            waist = 80f,
            chest = 100f,
            hips = 90f,
            arms = -10f,
            thighs = 55f,
            date = today
        )

        assertFailsWith<IllegalArgumentException> {
            bodyMeasurementsService.createBodyMeasurements(userId, request)
        }

        verify(exactly = 0) { bodyMeasurementsRepository.existsByUserIdAndDate(any(), any()) }
    }

    @Test
    fun `should throw error when thighs is negative`() {
        val userId = "user123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val request = NewBodyMeasurementsRequest(
            waist = 80f,
            chest = 100f,
            hips = 90f,
            arms = 30f,
            thighs = -10f,
            date = today
        )

        assertFailsWith<IllegalArgumentException> {
            bodyMeasurementsService.createBodyMeasurements(userId, request)
        }

        verify(exactly = 0) { bodyMeasurementsRepository.existsByUserIdAndDate(any(), any()) }
    }

    @Test
    fun `should return all body measurements`() {
        val userId = "user123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val bodyMeasurementsList = listOf(
            BodyMeasurements(
                id = "measurement1",
                userId = userId,
                waist = 80f,
                chest = 100f,
                hips = 90f,
                arms = 30f,
                thighs = 55f,
                date = today,
                createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            ),
            BodyMeasurements(
                id = "measurement2",
                userId = userId,
                waist = 79f,
                chest = 99f,
                hips = 89f,
                arms = 29f,
                thighs = 54f,
                date = today,
                createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            )
        )

        every { bodyMeasurementsRepository.getAllBodyMeasurements(userId) } returns bodyMeasurementsList

        val result = bodyMeasurementsService.getBodyMeasurements(userId)

        assertEquals(BodyMeasurementsResponse(results = bodyMeasurementsList), result)
        verify { bodyMeasurementsRepository.getAllBodyMeasurements(userId) }
    }
}
