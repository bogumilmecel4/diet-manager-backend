package services

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class FirebaseSignInClientImpl(
    private val apiKey: String,
    private val httpClient: HttpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }
) : FirebaseSignInClient {
    
    override suspend fun signInWithEmailPassword(email: String, password: String): FirebaseSignInResponse {
        val response = httpClient.post("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword") {
            parameter("key", apiKey)
            contentType(ContentType.Application.Json)
            setBody(FirebaseSignInRequest(email = email, password = password, returnSecureToken = true))
        }

        if (!response.status.isSuccess()) {
            throw IllegalStateException("Nie udało się zalogować przez Firebase")
        }

        return response.body()
    }
}
