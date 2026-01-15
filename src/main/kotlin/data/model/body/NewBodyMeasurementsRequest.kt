package data.model.body

import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NewBodyMeasurementsRequest(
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
    val date: LocalDate
)
