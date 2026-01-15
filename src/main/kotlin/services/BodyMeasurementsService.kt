package services

import com.google.cloud.Timestamp
import data.model.body.BodyMeasurements
import data.model.body.BodyMeasurementsDto
import data.model.body.BodyMeasurementsResponse
import data.model.body.NewBodyMeasurementsRequest
import data.repository.BodyMeasurementsRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import utils.extensions.roundTo1

class BodyMeasurementsService(
    private val bodyMeasurementsRepository: BodyMeasurementsRepository = BodyMeasurementsRepository()
) {

    fun createBodyMeasurements(userId: String, request: NewBodyMeasurementsRequest): BodyMeasurements {
        validate(request)

        val dateString = request.date.toString()
        require(!bodyMeasurementsRepository.existsByUserIdAndDate(userId, dateString)) {
            "Wpis dla tego dnia już istnieje"
        }

        val bodyMeasurementsDto = BodyMeasurementsDto(
            userId = userId,
            waist = request.waist.roundTo1(),
            chest = request.chest.roundTo1(),
            hips = request.hips.roundTo1(),
            arms = request.arms.roundTo1(),
            thighs = request.thighs.roundTo1(),
            date = dateString,
            createdAt = Timestamp.now()
        )

        return bodyMeasurementsRepository.createBodyMeasurements(bodyMeasurementsDto)
    }

    fun getBodyMeasurements(userId: String): BodyMeasurementsResponse {
        val results = bodyMeasurementsRepository.getAllBodyMeasurements(userId)
        return BodyMeasurementsResponse(results = results)
    }

    private fun validate(request: NewBodyMeasurementsRequest) {
        require(request.waist >= 0) { "Obwód talii nie może być ujemny" }
        require(request.chest >= 0) { "Obwód klatki piersiowej nie może być ujemny" }
        require(request.hips >= 0) { "Obwód bioder nie może być ujemny" }
        require(request.arms >= 0) { "Obwód ramion nie może być ujemny" }
        require(request.thighs >= 0) { "Obwód ud nie może być ujemny" }
        require(request.date <= Clock.System.todayIn(TimeZone.currentSystemDefault())) {
            "Data nie może być w przyszłości"
        }
    }
}
