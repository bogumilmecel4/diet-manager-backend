package data.model.weight

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeightEntryResponse(
    @SerialName("results")
    val results: List<WeightEntry>
)
