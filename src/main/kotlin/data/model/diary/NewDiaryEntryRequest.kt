package data.model.diary

import data.model.core.NutritionValues
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NewDiaryEntryRequest(
    @SerialName("product_id")
    val productId: String,

    @SerialName("amount")
    val amount: Float,

    @SerialName("date")
    val date: LocalDate,

    @SerialName("nutrition_values")
    val nutritionValues: NutritionValues,

    @SerialName("meal_name")
    val mealName: MealName
)
