package services

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserRecord
import data.model.auth.AuthResponse
import data.model.auth.LoginRequest
import data.model.auth.RegisterRequest
import data.model.core.NutritionValues
import data.model.user.User
import data.repository.UserRepository
import kotlin.NoSuchElementException

class AuthService(
    private val userRepository: UserRepository = UserRepository(),
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val signInClient: FirebaseSignInClient = FirebaseSignInClientImpl(System.getenv("FIREBASE_API_KEY")!!)
) {
    private val emailPattern = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    suspend fun register(request: RegisterRequest): AuthResponse {
        validateRegisterRequest(request)

        val createRequest = UserRecord.CreateRequest()
            .setEmail(request.email)
            .setPassword(request.password)
            .setDisplayName(request.username)

        val userRecord = firebaseAuth.createUser(createRequest)

        val user = User(
            id = userRecord.uid,
            email = request.email,
            username = request.username,
            // Default nutrition values
            nutritionValues = NutritionValues(
                calories = 2000,
                carbohydrates = 200f,
                protein = 100f,
                fat = 66.7f,
            )
        )
        userRepository.createUser(user)

        val signInResponse = signInClient.signInWithEmailPassword(request.email, request.password)

        return AuthResponse(
            idToken = signInResponse.idToken,
            refreshToken = signInResponse.refreshToken,
            user = user
        )
    }

    suspend fun login(request: LoginRequest): AuthResponse {
        require(request.email.matches(emailPattern)) { "Nieprawidłowy format adresu email" }
        
        val signInResponse = signInClient.signInWithEmailPassword(request.email, request.password)
        val user = userRepository.getUser(signInResponse.localId)
            ?: throw NoSuchElementException("Nie znaleziono użytkownika w bazie danych")

        return AuthResponse(
            idToken = signInResponse.idToken,
            refreshToken = signInResponse.refreshToken,
            user = user
        )
    }

    fun validateByUid(uid: String): User {
        return userRepository.getUser(uid)
            ?: throw IllegalStateException("Nie znaleziono użytkownika")
    }

    private fun validateRegisterRequest(request: RegisterRequest) {
        require(request.email.matches(emailPattern)) { "Nieprawidłowy format adresu email" }
        require(request.email.length <= 64) { "Email może mieć maksymalnie 64 znaki" }
        require(request.password.length >= 8) { "Hasło musi mieć co najmniej 8 znaków" }
        require(request.password.length <= 128) { "Hasło może mieć maksymalnie 128 znaków" }
        require(request.username.length <= 64) { "Nazwa użytkownika może mieć maksymalnie 64 znaki" }
    }
}