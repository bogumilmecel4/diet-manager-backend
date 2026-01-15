package services

import data.model.weight.NewWeightEntryRequest
import data.model.weight.WeightEntry
import data.model.weight.WeightEntryResponse
import data.repository.WeightRepository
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

class WeightServiceTest {

    private val weightRepository = mockk<WeightRepository>()
    private val weightService = WeightService(weightRepository)

    @Test
    fun `should create weight entry successfully`() {
        val userId = "user123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val request = NewWeightEntryRequest(weight = 75.5f, date = today)
        
        val expectedWeightEntry = WeightEntry(
            id = "entry123",
            userId = userId,
            weight = 75.5f,
            date = today,
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        )

        every { weightRepository.existsByUserIdAndDate(userId, today.toString()) } returns false
        every { weightRepository.createWeightEntry(any()) } returns expectedWeightEntry

        val result = weightService.createWeightEntry(userId, request)

        assertEquals(expectedWeightEntry, result)
        verify { weightRepository.existsByUserIdAndDate(userId, today.toString()) }
        verify { weightRepository.createWeightEntry(any()) }
    }

    @Test
    fun `should throw error when weight entry already exists for date`() {
        val userId = "user123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val request = NewWeightEntryRequest(weight = 75.5f, date = today)

        every { weightRepository.existsByUserIdAndDate(userId, today.toString()) } returns true

        assertFailsWith<IllegalArgumentException> {
            weightService.createWeightEntry(userId, request)
        }

        verify { weightRepository.existsByUserIdAndDate(userId, today.toString()) }
        verify(exactly = 0) { weightRepository.createWeightEntry(any()) }
    }

    @Test
    fun `should throw error when weight is zero or negative`() {
        val userId = "user123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        
        val requestZero = NewWeightEntryRequest(weight = 0f, date = today)
        assertFailsWith<IllegalArgumentException> {
            weightService.createWeightEntry(userId, requestZero)
        }

        val requestNegative = NewWeightEntryRequest(weight = -10f, date = today)
        assertFailsWith<IllegalArgumentException> {
            weightService.createWeightEntry(userId, requestNegative)
        }

        verify(exactly = 0) { weightRepository.existsByUserIdAndDate(any(), any()) }
    }

    @Test
    fun `should throw error when weight exceeds 500`() {
        val userId = "user123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val request = NewWeightEntryRequest(weight = 501f, date = today)

        assertFailsWith<IllegalArgumentException> {
            weightService.createWeightEntry(userId, request)
        }

        verify(exactly = 0) { weightRepository.existsByUserIdAndDate(any(), any()) }
    }

    @Test
    fun `should throw error when date is in future`() {
        val userId = "user123"
        val futureDate = Clock.System.todayIn(TimeZone.currentSystemDefault()).plus(1, kotlinx.datetime.DateTimeUnit.DAY)
        val request = NewWeightEntryRequest(weight = 75.5f, date = futureDate)

        assertFailsWith<IllegalArgumentException> {
            weightService.createWeightEntry(userId, request)
        }

        verify(exactly = 0) { weightRepository.existsByUserIdAndDate(any(), any()) }
    }

    @Test
    fun `should return all weight entries`() {
        val userId = "user123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val weightEntries = listOf(
            WeightEntry(
                id = "entry1",
                userId = userId,
                weight = 75.5f,
                date = today,
                createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            ),
            WeightEntry(
                id = "entry2",
                userId = userId,
                weight = 76.0f,
                date = today,
                createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            )
        )

        every { weightRepository.getAllWeightEntries(userId) } returns weightEntries

        val result = weightService.getWeightEntries(userId)

        assertEquals(WeightEntryResponse(results = weightEntries), result)
        verify { weightRepository.getAllWeightEntries(userId) }
    }
}
