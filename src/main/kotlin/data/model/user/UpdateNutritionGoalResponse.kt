package data.model.user

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateNutritionGoalResponse(
    @SerialName("user")
    val user: User
)
