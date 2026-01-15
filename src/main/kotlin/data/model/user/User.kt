package data.model.user

import data.model.core.NutritionValues
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class User(
    @SerialName("id")
    var id: String,

    @SerialName("email")
    var email: String,

    @SerialName("username")
    var username: String,

    @SerialName("nutrition_values")
    var nutritionValues: NutritionValues,

    @SerialName("user_information")
    var userInformation: UserInformation? = null,
)

@Serializable
data class UserDto(
    var id: String = "",
    var email: String = "",
    var username: String = "",
    var nutritionValues: NutritionValues = NutritionValues(),
    var userInformation: UserInformation? = null,
)

fun UserDto.toUser() = User(
    id = id,
    email = email,
    username = username,
    nutritionValues = nutritionValues,
    userInformation = userInformation,
)

