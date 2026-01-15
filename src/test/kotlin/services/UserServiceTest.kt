package services

import data.model.core.NutritionValues
import data.model.user.UpdateNutritionGoalRequest
import data.model.user.User
import data.repository.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class UserServiceTest {

    private val userRepository = mockk<UserRepository>()
    private val userService = UserService(userRepository)

    @Test
    fun `should update nutrition goal successfully`() {
        val userId = "user123"
        val request = UpdateNutritionGoalRequest(
            nutritionValues = NutritionValues(calories = 2500, carbohydrates = 300.67f, protein = 150.34f, fat = 80.89f)
        )

        val existingUser = User(
            id = userId,
            email = "test@test.com",
            username = "testuser",
            nutritionValues = NutritionValues(calories = 2000, carbohydrates = 250f, protein = 100f, fat = 66.7f)
        )

        every { userRepository.getUser(userId) } returns existingUser
        every { userRepository.updateUser(any()) } returns Unit

        val result = userService.updateNutritionGoal(userId, request)

        assertEquals(userId, result.user.id)
        assertEquals(2500, result.user.nutritionValues.calories)
        assertEquals(300.7f, result.user.nutritionValues.carbohydrates)
        assertEquals(150.3f, result.user.nutritionValues.protein)
        assertEquals(80.9f, result.user.nutritionValues.fat)
        verify { userRepository.getUser(userId) }
        verify { userRepository.updateUser(any()) }
    }

    @Test
    fun `should throw error when user not found`() {
        val userId = "user123"
        val request = UpdateNutritionGoalRequest(
            nutritionValues = NutritionValues(calories = 2500, carbohydrates = 300f, protein = 150f, fat = 80f)
        )

        every { userRepository.getUser(userId) } returns null

        assertFailsWith<NoSuchElementException> {
            userService.updateNutritionGoal(userId, request)
        }

        verify { userRepository.getUser(userId) }
        verify(exactly = 0) { userRepository.updateUser(any()) }
    }

    @Test
    fun `should throw error when calories are negative`() {
        val userId = "user123"
        val request = UpdateNutritionGoalRequest(
            nutritionValues = NutritionValues(calories = -100, carbohydrates = 300f, protein = 150f, fat = 80f)
        )

        assertFailsWith<IllegalArgumentException> {
            userService.updateNutritionGoal(userId, request)
        }

        verify(exactly = 0) { userRepository.getUser(any()) }
    }

    @Test
    fun `should throw error when protein is negative`() {
        val userId = "user123"
        val request = UpdateNutritionGoalRequest(
            nutritionValues = NutritionValues(calories = 2500, carbohydrates = 300f, protein = -50f, fat = 80f)
        )

        assertFailsWith<IllegalArgumentException> {
            userService.updateNutritionGoal(userId, request)
        }

        verify(exactly = 0) { userRepository.getUser(any()) }
    }

    @Test
    fun `should throw error when carbohydrates are negative`() {
        val userId = "user123"
        val request = UpdateNutritionGoalRequest(
            nutritionValues = NutritionValues(calories = 2500, carbohydrates = -100f, protein = 150f, fat = 80f)
        )

        assertFailsWith<IllegalArgumentException> {
            userService.updateNutritionGoal(userId, request)
        }

        verify(exactly = 0) { userRepository.getUser(any()) }
    }

    @Test
    fun `should throw error when fat is negative`() {
        val userId = "user123"
        val request = UpdateNutritionGoalRequest(
            nutritionValues = NutritionValues(calories = 2500, carbohydrates = 300f, protein = 150f, fat = -20f)
        )

        assertFailsWith<IllegalArgumentException> {
            userService.updateNutritionGoal(userId, request)
        }

        verify(exactly = 0) { userRepository.getUser(any()) }
    }
}
