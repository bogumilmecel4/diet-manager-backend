package services

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserRecord
import data.model.auth.LoginRequest
import data.model.auth.RegisterRequest
import data.model.core.NutritionValues
import data.model.user.User
import data.repository.UserRepository
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@Suppress("JUnitMalformedDeclaration")
class AuthServiceTest {

    private val userRepository = mockk<UserRepository>(relaxed = true)
    private val firebaseAuth = mockk<FirebaseAuth>(relaxed = true)
    private val signInClient = mockk<FirebaseSignInClient>(relaxed = true)
    private val authService = AuthService(userRepository, firebaseAuth, signInClient)

    @Test
    fun `should validate by uid successfully`() {
        val uid = "user123"
        val user = User(
            id = uid,
            email = "test@test.com",
            username = "testuser",
            nutritionValues = NutritionValues()
        )

        every { userRepository.getUser(uid) } returns user

        val result = authService.validateByUid(uid)

        assertEquals(user, result)
        verify { userRepository.getUser(uid) }
    }

    @Test
    fun `should throw error when user not found`() {
        val uid = "user123"

        every { userRepository.getUser(uid) } returns null

        assertFailsWith<IllegalStateException> {
            authService.validateByUid(uid)
        }

        verify { userRepository.getUser(uid) }
    }

    @Test
    fun `should register user successfully`() = runBlocking {
        val request = RegisterRequest(
            email = "test@test.com",
            password = "password123",
            username = "testuser"
        )
        val uid = "user123"
        val userRecord = mockk<UserRecord>()
        val user = User(
            id = uid,
            email = request.email,
            username = request.username,
            nutritionValues = NutritionValues(
                calories = 2000,
                carbohydrates = 200f,
                protein = 100f,
                fat = 66.7f
            )
        )

        every { userRecord.uid } returns uid
        coEvery { firebaseAuth.createUser(any()) } returns userRecord
        every { userRepository.createUser(any()) } just Runs

        val firebaseSignInResponse = FirebaseSignInResponse(
            idToken = "test-id-token",
            localId = uid,
            email = request.email,
            refreshToken = "test-refresh-token",
            expiresIn = "3600"
        )

        coEvery { signInClient.signInWithEmailPassword(request.email, request.password) } returns firebaseSignInResponse

        val result = authService.register(request)

        assertEquals(user, result.user)
        assertEquals("test-id-token", result.idToken)
        assertEquals("test-refresh-token", result.refreshToken)
        verify { userRepository.createUser(any()) }
    }

    @Test
    fun `should throw error when email is invalid`() = runBlocking {
        val request = RegisterRequest(
            email = "invalid-email",
            password = "password123",
            username = "testuser"
        )

        assertFailsWith<IllegalArgumentException> {
            authService.register(request)
        }
    }

    @Test
    fun `should throw error when password is too short`() = runBlocking {
        val request = RegisterRequest(
            email = "test@test.com",
            password = "short",
            username = "testuser"
        )

        assertFailsWith<IllegalArgumentException> {
            authService.register(request)
        }
    }

    @Test
    fun `should throw error when email is too long`() = runBlocking {
        val request = RegisterRequest(
            email = "a".repeat(65) + "@test.com",
            password = "password123",
            username = "testuser"
        )

        assertFailsWith<IllegalArgumentException> {
            authService.register(request)
        }
    }

    @Test
    fun `should throw error when password is too long`() = runBlocking {
        val request = RegisterRequest(
            email = "test@test.com",
            password = "a".repeat(129),
            username = "testuser"
        )

        assertFailsWith<IllegalArgumentException> {
            authService.register(request)
        }
    }

    @Test
    fun `should throw error when username is too long`() = runBlocking {
        val request = RegisterRequest(
            email = "test@test.com",
            password = "password123",
            username = "a".repeat(65)
        )

        assertFailsWith<IllegalArgumentException> {
            authService.register(request)
        }
    }

    @Test
    fun `should throw error when login email format is invalid`() = runBlocking {
        val request = LoginRequest(
            email = "invalid-email",
            password = "password123"
        )

        assertFailsWith<IllegalArgumentException> {
            authService.login(request)
        }
    }

    @Test
    fun `should throw error when login credentials are invalid`() = runBlocking {
        val request = LoginRequest(
            email = "test@test.com",
            password = "wrongpassword"
        )

        coEvery { signInClient.signInWithEmailPassword(request.email, request.password) } throws IllegalStateException("Nie udało się zalogować przez Firebase")

        assertFailsWith<IllegalStateException> {
            authService.login(request)
        }
    }

    @Test
    fun `should login user successfully`() = runBlocking {
        val request = LoginRequest(
            email = "test@test.com",
            password = "password123"
        )
        val uid = "user123"
        val user = User(
            id = uid,
            email = request.email,
            username = "testuser",
            nutritionValues = NutritionValues()
        )

        val firebaseSignInResponse = FirebaseSignInResponse(
            idToken = "test-id-token",
            localId = uid,
            email = request.email,
            refreshToken = "test-refresh-token",
            expiresIn = "3600"
        )

        coEvery { signInClient.signInWithEmailPassword(request.email, request.password) } returns firebaseSignInResponse
        every { userRepository.getUser(uid) } returns user

        val result = authService.login(request)

        assertEquals(user, result.user)
        assertEquals("test-id-token", result.idToken)
        assertEquals("test-refresh-token", result.refreshToken)
        verify { userRepository.getUser(uid) }
    }

    @Test
    fun `should throw error when user not found during login`() = runBlocking {
        val request = LoginRequest(
            email = "test@test.com",
            password = "password123"
        )
        val uid = "user123"

        val firebaseSignInResponse = FirebaseSignInResponse(
            idToken = "test-id-token",
            localId = uid,
            email = request.email,
            refreshToken = "test-refresh-token",
            expiresIn = "3600"
        )

        coEvery { signInClient.signInWithEmailPassword(request.email, request.password) } returns firebaseSignInResponse
        every { userRepository.getUser(uid) } returns null

        assertFailsWith<NoSuchElementException> {
            authService.login(request)
        }

        verify { userRepository.getUser(uid) }
    }
}
