package data.model.diary

import data.model.core.NutritionValues
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EditDiaryEntryRequest(
    @SerialName("amount")
    val amount: Float,

    @SerialName("nutrition_values")
    val nutritionValues: NutritionValues
)
