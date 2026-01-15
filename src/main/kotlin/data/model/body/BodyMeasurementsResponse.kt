package data.model.body

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BodyMeasurementsResponse(
    @SerialName("results")
    val results: List<BodyMeasurements>
)
