package services

import com.google.cloud.Timestamp
import data.model.core.NutritionValues
import data.model.diary.DiaryEntry
import data.model.diary.DiaryEntryDto
import data.model.diary.DiaryResponse
import data.model.diary.EditDiaryEntryRequest
import data.model.diary.NewDiaryEntryRequest
import data.repository.DiaryRepository
import data.repository.ProductRepository
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import utils.extensions.roundTo1
import kotlin.NoSuchElementException

class DiaryService(
    private val diaryRepository: DiaryRepository = DiaryRepository(),
    private val productRepository: ProductRepository = ProductRepository()
) {

    fun createDiaryEntry(userId: String, request: NewDiaryEntryRequest): DiaryEntry {
        validate(request)
        
        val product = productRepository.getProduct(request.productId)
            ?: throw NoSuchElementException("Nie znaleziono produktu")

        val diaryEntryDto = DiaryEntryDto(
            nutritionValues = NutritionValues(
                calories = request.nutritionValues.calories,
                carbohydrates = request.nutritionValues.carbohydrates.roundTo1(),
                protein = request.nutritionValues.protein.roundTo1(),
                fat = request.nutritionValues.fat.roundTo1()
            ),
            date = request.date.toString(),
            userId = userId,
            mealName = request.mealName,
            measurementUnit = product.measurementUnit,
            productName = product.name,
            productId = request.productId,
            amount = request.amount.roundTo1(),
            createdAt = Timestamp.now()
        )

        return diaryRepository.createDiaryEntry(diaryEntryDto)
    }

    fun getDiaryEntriesByDate(userId: String, date: String): DiaryResponse {
        val results = diaryRepository.findByUserIdAndDate(userId, date)
        return DiaryResponse(results = results)
    }

    fun updateDiaryEntry(userId: String, entryId: String, request: EditDiaryEntryRequest): DiaryEntry {
        validate(request)
        
        val existingEntry = diaryRepository.getDiaryEntry(entryId)
            ?: throw NoSuchElementException("Nie znaleziono wpisu w dzienniku")

        require(existingEntry.userId == userId) { "Brak dostępu do tego zasobu" }

        val updatedDto = DiaryEntryDto(
            id = entryId,
            nutritionValues = NutritionValues(
                calories = request.nutritionValues.calories,
                carbohydrates = request.nutritionValues.carbohydrates.roundTo1(),
                protein = request.nutritionValues.protein.roundTo1(),
                fat = request.nutritionValues.fat.roundTo1()
            ),
            date = existingEntry.date.toString(),
            userId = existingEntry.userId,
            mealName = existingEntry.mealName,
            measurementUnit = existingEntry.measurementUnit,
            productName = existingEntry.productName,
            productId = existingEntry.productId,
            amount = request.amount.roundTo1(),
            createdAt = existingEntry.createdAt.toInstant(TimeZone.currentSystemDefault())
                .toEpochMilliseconds()
                .let { Timestamp.ofTimeSecondsAndNanos(it / 1000, ((it % 1000) * 1000000).toInt()) }
        )

        return diaryRepository.updateDiaryEntry(entryId, updatedDto)
    }

    fun deleteDiaryEntry(userId: String, entryId: String) {
        val diaryEntry = diaryRepository.getDiaryEntry(entryId)
            ?: throw NoSuchElementException("Nie znaleziono wpisu w dzienniku")

        require(diaryEntry.userId == userId) { "Brak dostępu do tego zasobu" }

        diaryRepository.deleteDiaryEntry(entryId)
    }

    private fun validate(request: NewDiaryEntryRequest) {
        require(request.amount > 0) { "Ilość nie może być ujemna" }
        require(request.nutritionValues.calories >= 0) { "Kalorie nie mogą być ujemne" }
        require(request.nutritionValues.carbohydrates >= 0) { "Węglowodany nie mogą być ujemne" }
        require(request.nutritionValues.protein >= 0) { "Białko nie może być ujemne" }
        require(request.nutritionValues.fat >= 0) { "Tłuszcz nie może być ujemny" }
    }

    private fun validate(request: EditDiaryEntryRequest) {
        require(request.amount > 0) { "Ilość nie może być ujemna" }
        require(request.nutritionValues.calories >= 0) { "Kalorie nie mogą być ujemne" }
        require(request.nutritionValues.carbohydrates >= 0) { "Węglowodany nie mogą być ujemne" }
        require(request.nutritionValues.protein >= 0) { "Białko nie może być ujemne" }
        require(request.nutritionValues.fat >= 0) { "Tłuszcz nie może być ujemny" }
    }
}
