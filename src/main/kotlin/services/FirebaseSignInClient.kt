package services

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

interface FirebaseSignInClient {
    suspend fun signInWithEmailPassword(email: String, password: String): FirebaseSignInResponse
}

@Serializable
data class FirebaseSignInRequest(
    @SerialName("email")
    val email: String,
    @SerialName("password")
    val password: String,
    @SerialName("returnSecureToken")
    val returnSecureToken: Boolean
)

@Serializable
data class FirebaseSignInResponse(
    @SerialName("idToken")
    val idToken: String,
    @SerialName("localId")
    val localId: String,
    @SerialName("email")
    val email: String,
    @SerialName("refreshToken")
    val refreshToken: String,
    @SerialName("expiresIn")
    val expiresIn: String
)
