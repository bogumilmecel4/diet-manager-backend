package data.model.body

import com.google.cloud.Timestamp
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BodyMeasurements(
    @SerialName("id")
    val id: String,

    @SerialName("user_id")
    val userId: String,

    @SerialName("waist")
    val waist: Float,

    @SerialName("chest")
    val chest: Float,

    @SerialName("hips")
    val hips: Float,

    @SerialName("arms")
    val arms: Float,

    @SerialName("thighs")
    val thighs: Float,

    @SerialName("date")
    val date: LocalDate,

    @SerialName("created_at")
    val createdAt: LocalDateTime
)

data class BodyMeasurementsDto(
    var id: String = "",
    var userId: String = "",
    var waist: Float = 0f,
    var chest: Float = 0f,
    var hips: Float = 0f,
    var arms: Float = 0f,
    var thighs: Float = 0f,
    var date: String = "",
    var createdAt: Timestamp = Timestamp.now()
)

fun BodyMeasurementsDto.toBodyMeasurements() = BodyMeasurements(
    id = id,
    userId = userId,
    waist = waist,
    chest = chest,
    hips = hips,
    arms = arms,
    thighs = thighs,
    date = LocalDate.parse(date),
    createdAt = createdAt.toDate().toInstant()
        .let { kotlinx.datetime.Instant.fromEpochMilliseconds(it.toEpochMilli()) }
        .toLocalDateTime(TimeZone.currentSystemDefault())
)