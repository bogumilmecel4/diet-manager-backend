package data.model.user

import data.model.core.NutritionValues
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateNutritionGoalRequest(
    @SerialName("nutrition_values")
    val nutritionValues: NutritionValues
)
