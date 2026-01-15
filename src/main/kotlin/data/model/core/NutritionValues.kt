package data.model.core

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NutritionValues(
    @SerialName("calories")
    val calories: Int = 0,

    @SerialName("carbohydrates")
    val carbohydrates: Float = 0f,

    @SerialName("protein")
    val protein: Float = 0f,

    @SerialName("fat")
    val fat: Float = 0f
)

