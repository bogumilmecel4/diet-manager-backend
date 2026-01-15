package services

import com.google.cloud.Timestamp
import data.model.weight.NewWeightEntryRequest
import data.model.weight.WeightEntry
import data.model.weight.WeightEntryDto
import data.model.weight.WeightEntryResponse
import data.repository.WeightRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import utils.extensions.roundTo1

class WeightService(
    private val weightRepository: WeightRepository = WeightRepository()
) {

    fun createWeightEntry(userId: String, request: NewWeightEntryRequest): WeightEntry {
        validate(request)

        val dateString = request.date.toString()
        require(!weightRepository.existsByUserIdAndDate(userId, dateString)) {
            "Wpis dla tego dnia już istnieje"
        }

        val weightEntryDto = WeightEntryDto(
            userId = userId,
            weight = request.weight.roundTo1(),
            date = dateString,
            createdAt = Timestamp.now()
        )

        return weightRepository.createWeightEntry(weightEntryDto)
    }

    fun getWeightEntries(userId: String): WeightEntryResponse {
        val results = weightRepository.getAllWeightEntries(userId)
        return WeightEntryResponse(results = results)
    }

    private fun validate(request: NewWeightEntryRequest) {
        require(request.weight > 0) { "Waga nie może być ujemna" }
        require(request.weight <= 500f) { "Waga nie może przekraczać 500 kg" }
        
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        require(request.date <= today) { "Data nie może być w przyszłości" }
    }
}
