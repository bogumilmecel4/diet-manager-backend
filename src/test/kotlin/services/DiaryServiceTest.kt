package services

import data.model.core.NutritionValues
import data.model.diary.DiaryEntry
import data.model.diary.DiaryResponse
import data.model.diary.EditDiaryEntryRequest
import data.model.diary.MealName
import data.model.diary.NewDiaryEntryRequest
import data.model.product.MeasurementUnit
import data.model.product.Product
import data.repository.DiaryRepository
import data.repository.ProductRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DiaryServiceTest {

    private val diaryRepository = mockk<DiaryRepository>()
    private val productRepository = mockk<ProductRepository>()
    private val diaryService = DiaryService(diaryRepository, productRepository)

    @Test
    fun `should create diary entry successfully`() {
        val userId = "user123"
        val productId = "product123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val request = NewDiaryEntryRequest(
            productId = productId,
            amount = 100.67f,
            date = today,
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30.45f, protein = 10.23f, fat = 5.89f),
            mealName = MealName.BREAKFAST
        )

        val product = Product(
            id = productId,
            name = "Test Product",
            userId = userId,
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30f, protein = 10f, fat = 5f),
            measurementUnit = MeasurementUnit.GRAMS,
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        )

        val expectedDiaryEntry = DiaryEntry(
            id = "entry123",
            userId = userId,
            productId = productId,
            productName = "Test Product",
            amount = 100.7f,
            date = today,
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30.5f, protein = 10.2f, fat = 5.9f),
            mealName = MealName.BREAKFAST,
            measurementUnit = MeasurementUnit.GRAMS,
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        )

        every { productRepository.getProduct(productId) } returns product
        every { diaryRepository.createDiaryEntry(any()) } returns expectedDiaryEntry

        val result = diaryService.createDiaryEntry(userId, request)

        assertEquals(expectedDiaryEntry, result)
        verify { productRepository.getProduct(productId) }
        verify { diaryRepository.createDiaryEntry(any()) }
    }

    @Test
    fun `should throw error when product not found`() {
        val userId = "user123"
        val productId = "product123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val request = NewDiaryEntryRequest(
            productId = productId,
            amount = 100f,
            date = today,
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30f, protein = 10f, fat = 5f),
            mealName = MealName.BREAKFAST
        )

        every { productRepository.getProduct(productId) } returns null

        assertFailsWith<NoSuchElementException> {
            diaryService.createDiaryEntry(userId, request)
        }

        verify { productRepository.getProduct(productId) }
        verify(exactly = 0) { diaryRepository.createDiaryEntry(any()) }
    }

    @Test
    fun `should throw error when amount is negative`() {
        val userId = "user123"
        val productId = "product123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val request = NewDiaryEntryRequest(
            productId = productId,
            amount = -10f,
            date = today,
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30f, protein = 10f, fat = 5f),
            mealName = MealName.BREAKFAST
        )

        assertFailsWith<IllegalArgumentException> {
            diaryService.createDiaryEntry(userId, request)
        }

        verify(exactly = 0) { productRepository.getProduct(any()) }
        verify(exactly = 0) { diaryRepository.createDiaryEntry(any()) }
    }

    @Test
    fun `should throw error when nutrition value is negative`() {
        val userId = "user123"
        val productId = "product123"
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        
        val requestWithNegativeCalories = NewDiaryEntryRequest(
            productId = productId,
            amount = 100f,
            date = today,
            nutritionValues = NutritionValues(calories = -50, carbohydrates = 30f, protein = 10f, fat = 5f),
            mealName = MealName.BREAKFAST
        )

        assertFailsWith<IllegalArgumentException> {
            diaryService.createDiaryEntry(userId, requestWithNegativeCalories)
        }

        val requestWithNegativeCarbs = NewDiaryEntryRequest(
            productId = productId,
            amount = 100f,
            date = today,
            nutritionValues = NutritionValues(calories = 200, carbohydrates = -10f, protein = 10f, fat = 5f),
            mealName = MealName.BREAKFAST
        )

        assertFailsWith<IllegalArgumentException> {
            diaryService.createDiaryEntry(userId, requestWithNegativeCarbs)
        }

        val requestWithNegativeProtein = NewDiaryEntryRequest(
            productId = productId,
            amount = 100f,
            date = today,
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30f, protein = -5f, fat = 5f),
            mealName = MealName.BREAKFAST
        )

        assertFailsWith<IllegalArgumentException> {
            diaryService.createDiaryEntry(userId, requestWithNegativeProtein)
        }

        val requestWithNegativeFat = NewDiaryEntryRequest(
            productId = productId,
            amount = 100f,
            date = today,
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30f, protein = 10f, fat = -2f),
            mealName = MealName.BREAKFAST
        )

        assertFailsWith<IllegalArgumentException> {
            diaryService.createDiaryEntry(userId, requestWithNegativeFat)
        }

        verify(exactly = 0) { productRepository.getProduct(any()) }
        verify(exactly = 0) { diaryRepository.createDiaryEntry(any()) }
    }

    @Test
    fun `should return diary entries by date`() {
        val userId = "user123"
        val date = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val dateString = date.toString()

        val diaryEntries = listOf(
            DiaryEntry(
                id = "entry1",
                userId = userId,
                productId = "product1",
                productName = "Product 1",
                amount = 100f,
                date = date,
                nutritionValues = NutritionValues(calories = 200, carbohydrates = 30f, protein = 10f, fat = 5f),
                mealName = MealName.BREAKFAST,
                measurementUnit = MeasurementUnit.GRAMS,
                createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            )
        )

        every { diaryRepository.findByUserIdAndDate(userId, dateString) } returns diaryEntries

        val result = diaryService.getDiaryEntriesByDate(userId, dateString)

        assertEquals(DiaryResponse(results = diaryEntries), result)
        verify { diaryRepository.findByUserIdAndDate(userId, dateString) }
    }

    @Test
    fun `should delete diary entry successfully`() {
        val userId = "user123"
        val entryId = "entry123"

        val diaryEntry = DiaryEntry(
            id = entryId,
            userId = userId,
            productId = "product1",
            productName = "Product 1",
            amount = 100f,
            date = Clock.System.todayIn(TimeZone.currentSystemDefault()),
            nutritionValues = NutritionValues(),
            mealName = MealName.BREAKFAST,
            measurementUnit = MeasurementUnit.GRAMS,
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        )

        every { diaryRepository.getDiaryEntry(entryId) } returns diaryEntry
        every { diaryRepository.deleteDiaryEntry(entryId) } returns Unit

        diaryService.deleteDiaryEntry(userId, entryId)

        verify { diaryRepository.getDiaryEntry(entryId) }
        verify { diaryRepository.deleteDiaryEntry(entryId) }
    }

    @Test
    fun `should throw error when diary entry not found`() {
        val userId = "user123"
        val entryId = "entry123"

        every { diaryRepository.getDiaryEntry(entryId) } returns null

        assertFailsWith<NoSuchElementException> {
            diaryService.deleteDiaryEntry(userId, entryId)
        }

        verify { diaryRepository.getDiaryEntry(entryId) }
        verify(exactly = 0) { diaryRepository.deleteDiaryEntry(any()) }
    }

    @Test
    fun `should throw error when trying to delete entry of different user`() {
        val userId = "user123"
        val otherUserId = "user456"
        val entryId = "entry123"

        val diaryEntry = DiaryEntry(
            id = entryId,
            userId = otherUserId,
            productId = "product1",
            productName = "Product 1",
            amount = 100f,
            date = Clock.System.todayIn(TimeZone.currentSystemDefault()),
            nutritionValues = NutritionValues(),
            mealName = MealName.BREAKFAST,
            measurementUnit = MeasurementUnit.GRAMS,
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        )

        every { diaryRepository.getDiaryEntry(entryId) } returns diaryEntry

        assertFailsWith<IllegalArgumentException> {
            diaryService.deleteDiaryEntry(userId, entryId)
        }

        verify { diaryRepository.getDiaryEntry(entryId) }
        verify(exactly = 0) { diaryRepository.deleteDiaryEntry(any()) }
    }

    @Test
    fun `should update diary entry successfully`() {
        val userId = "user123"
        val entryId = "entry123"
        val existingEntry = DiaryEntry(
            id = entryId,
            userId = userId,
            productId = "product1",
            productName = "Product 1",
            amount = 100f,
            date = Clock.System.todayIn(TimeZone.currentSystemDefault()),
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30f, protein = 10f, fat = 5f),
            mealName = MealName.BREAKFAST,
            measurementUnit = MeasurementUnit.GRAMS,
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        )

        val request = EditDiaryEntryRequest(
            amount = 150.78f,
            nutritionValues = NutritionValues(calories = 300, carbohydrates = 45.67f, protein = 15.34f, fat = 8.92f)
        )

        val updatedEntry = existingEntry.copy(
            amount = 150.8f,
            nutritionValues = NutritionValues(calories = 300, carbohydrates = 45.7f, protein = 15.3f, fat = 8.9f)
        )

        every { diaryRepository.getDiaryEntry(entryId) } returns existingEntry
        every { diaryRepository.updateDiaryEntry(entryId, any()) } returns updatedEntry

        val result = diaryService.updateDiaryEntry(userId, entryId, request)

        assertEquals(updatedEntry.amount, result.amount)
        assertEquals(updatedEntry.nutritionValues, result.nutritionValues)
        verify { diaryRepository.getDiaryEntry(entryId) }
        verify { diaryRepository.updateDiaryEntry(entryId, any()) }
    }

    @Test
    fun `should throw error when update amount is negative`() {
        val userId = "user123"
        val entryId = "entry123"
        val request = EditDiaryEntryRequest(
            amount = -10f,
            nutritionValues = NutritionValues(calories = 300, carbohydrates = 45f, protein = 15f, fat = 8f)
        )

        assertFailsWith<IllegalArgumentException> {
            diaryService.updateDiaryEntry(userId, entryId, request)
        }

        verify(exactly = 0) { diaryRepository.getDiaryEntry(any()) }
        verify(exactly = 0) { diaryRepository.updateDiaryEntry(any(), any()) }
    }

    @Test
    fun `should throw error when diary entry not found during update`() {
        val userId = "user123"
        val entryId = "entry123"
        val request = EditDiaryEntryRequest(
            amount = 150f,
            nutritionValues = NutritionValues(calories = 300, carbohydrates = 45f, protein = 15f, fat = 8f)
        )

        every { diaryRepository.getDiaryEntry(entryId) } returns null

        assertFailsWith<NoSuchElementException> {
            diaryService.updateDiaryEntry(userId, entryId, request)
        }

        verify { diaryRepository.getDiaryEntry(entryId) }
        verify(exactly = 0) { diaryRepository.updateDiaryEntry(any(), any()) }
    }

    @Test
    fun `should throw error when trying to update entry of different user`() {
        val userId = "user123"
        val otherUserId = "user456"
        val entryId = "entry123"

        val diaryEntry = DiaryEntry(
            id = entryId,
            userId = otherUserId,
            productId = "product1",
            productName = "Product 1",
            amount = 100f,
            date = Clock.System.todayIn(TimeZone.currentSystemDefault()),
            nutritionValues = NutritionValues(),
            mealName = MealName.BREAKFAST,
            measurementUnit = MeasurementUnit.GRAMS,
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        )

        val request = EditDiaryEntryRequest(
            amount = 150f,
            nutritionValues = NutritionValues(calories = 300, carbohydrates = 45f, protein = 15f, fat = 8f)
        )

        every { diaryRepository.getDiaryEntry(entryId) } returns diaryEntry

        assertFailsWith<IllegalArgumentException> {
            diaryService.updateDiaryEntry(userId, entryId, request)
        }

        verify { diaryRepository.getDiaryEntry(entryId) }
        verify(exactly = 0) { diaryRepository.updateDiaryEntry(any(), any()) }
    }
}
