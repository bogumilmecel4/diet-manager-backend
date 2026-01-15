package data.model.diary

import kotlinx.serialization.Serializable

@Suppress("unused")
@Serializable
enum class MealName {
    BREAKFAST,
    LUNCH,
    DINNER,
    SNACK
}
