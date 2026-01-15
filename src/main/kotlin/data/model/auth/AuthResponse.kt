package data.model.auth

import data.model.user.User
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthResponse(
    @SerialName("id_token")
    val idToken: String,

    @SerialName("refresh_token")
    val refreshToken: String,
    @SerialName("user")
    val user: User,
)