package data.model.weight

import com.google.cloud.Timestamp
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeightEntry(
    @SerialName("id")
    val id: String,

    @SerialName("user_id")
    val userId: String,

    @SerialName("weight")
    val weight: Float,

    @SerialName("date")
    val date: LocalDate,

    @SerialName("created_at")
    val createdAt: LocalDateTime
)

data class WeightEntryDto(
    var id: String = "",
    var userId: String = "",
    var weight: Float = 0f,
    var date: String = "",
    var createdAt: Timestamp = Timestamp.now()
)

fun WeightEntryDto.toWeightEntry() = WeightEntry(
    id = id,
    userId = userId,
    weight = weight,
    date = LocalDate.parse(date),
    createdAt = createdAt.toDate().toInstant()
        .let { kotlinx.datetime.Instant.fromEpochMilliseconds(it.toEpochMilli()) }
        .toLocalDateTime(TimeZone.currentSystemDefault())
)
