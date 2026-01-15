package data.model.weight

import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NewWeightEntryRequest(
    @SerialName("weight")
    val weight: Float,

    @SerialName("date")
    val date: LocalDate
)