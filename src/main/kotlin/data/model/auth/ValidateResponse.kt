package data.model.auth

import data.model.user.User
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ValidateResponse(
    @SerialName("user")
    val user: User
)

