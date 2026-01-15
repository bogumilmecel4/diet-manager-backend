package services

import data.model.core.NutritionValues
import data.model.user.*
import data.model.weight.WeightEntry
import data.repository.UserRepository
import data.repository.WeightRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class IntroductionServiceTest {

    private val userRepository = mockk<UserRepository>()
    private val weightRepository = mockk<WeightRepository>()
    private val introductionService = IntroductionService(userRepository, weightRepository)

    @Test
    fun `should finish introduction successfully`() {
        val userId = "user123"
        val request = IntroductionRequest(
            gender = Gender.MALE,
            age = 30,
            height = 180,
            weight = 80f,
            typeOfWork = TypeOfWork.MIXED,
            activityLevel = ActivityLevel.MODERATE,
            workoutCountWeek = WorkoutCountWeek.AVERAGE,
            desiredWeight = DesiredWeight.KEEP
        )

        val existingUser = User(
            id = userId,
            email = "test@test.com",
            username = "testuser",
            nutritionValues = NutritionValues()
        )

        val expectedWeightEntry = WeightEntry(
            id = "entry123",
            userId = userId,
            weight = 80f,
            date = Clock.System.todayIn(TimeZone.currentSystemDefault()),
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        )

        every { userRepository.getUser(userId) } returns existingUser
        every { userRepository.updateUser(any()) } returns Unit
        every { weightRepository.createWeightEntry(any()) } returns expectedWeightEntry

        val result = introductionService.finishIntroduction(userId, request)

        assertEquals(userId, result.id)
        assertEquals(request.weight, result.userInformation?.initialWeight)
        assertEquals(request.height, result.userInformation?.initialHeight)
        verify { userRepository.getUser(userId) }
        verify { userRepository.updateUser(any()) }
        verify { weightRepository.createWeightEntry(any()) }
    }

    @Test
    fun `should throw error when age is zero or negative`() {
        val userId = "user123"
        
        val requestZero = IntroductionRequest(
            gender = Gender.MALE,
            age = 0,
            height = 180,
            weight = 80f,
            typeOfWork = TypeOfWork.MIXED,
            activityLevel = ActivityLevel.MODERATE,
            workoutCountWeek = WorkoutCountWeek.AVERAGE,
            desiredWeight = DesiredWeight.KEEP
        )

        assertFailsWith<IllegalArgumentException> {
            introductionService.finishIntroduction(userId, requestZero)
        }

        val requestNegative = IntroductionRequest(
            gender = Gender.MALE,
            age = -5,
            height = 180,
            weight = 80f,
            typeOfWork = TypeOfWork.MIXED,
            activityLevel = ActivityLevel.MODERATE,
            workoutCountWeek = WorkoutCountWeek.AVERAGE,
            desiredWeight = DesiredWeight.KEEP
        )

        assertFailsWith<IllegalArgumentException> {
            introductionService.finishIntroduction(userId, requestNegative)
        }

        verify(exactly = 0) { userRepository.getUser(any()) }
    }

    @Test
    fun `should throw error when age is too high`() {
        val userId = "user123"
        val request = IntroductionRequest(
            gender = Gender.MALE,
            age = 121,
            height = 180,
            weight = 80f,
            typeOfWork = TypeOfWork.MIXED,
            activityLevel = ActivityLevel.MODERATE,
            workoutCountWeek = WorkoutCountWeek.AVERAGE,
            desiredWeight = DesiredWeight.KEEP
        )

        assertFailsWith<IllegalArgumentException> {
            introductionService.finishIntroduction(userId, request)
        }

        verify(exactly = 0) { userRepository.getUser(any()) }
    }

    @Test
    fun `should throw error when height is negative`() {
        val userId = "user123"
        val request = IntroductionRequest(
            gender = Gender.MALE,
            age = 30,
            height = -10,
            weight = 80f,
            typeOfWork = TypeOfWork.MIXED,
            activityLevel = ActivityLevel.MODERATE,
            workoutCountWeek = WorkoutCountWeek.AVERAGE,
            desiredWeight = DesiredWeight.KEEP
        )

        assertFailsWith<IllegalArgumentException> {
            introductionService.finishIntroduction(userId, request)
        }

        verify(exactly = 0) { userRepository.getUser(any()) }
    }

    @Test
    fun `should throw error when height is too high`() {
        val userId = "user123"
        val request = IntroductionRequest(
            gender = Gender.MALE,
            age = 30,
            height = 301,
            weight = 80f,
            typeOfWork = TypeOfWork.MIXED,
            activityLevel = ActivityLevel.MODERATE,
            workoutCountWeek = WorkoutCountWeek.AVERAGE,
            desiredWeight = DesiredWeight.KEEP
        )

        assertFailsWith<IllegalArgumentException> {
            introductionService.finishIntroduction(userId, request)
        }

        verify(exactly = 0) { userRepository.getUser(any()) }
    }

    @Test
    fun `should throw error when weight is too low`() {
        val userId = "user123"
        val request = IntroductionRequest(
            gender = Gender.MALE,
            age = 30,
            height = 180,
            weight = 0f,
            typeOfWork = TypeOfWork.MIXED,
            activityLevel = ActivityLevel.MODERATE,
            workoutCountWeek = WorkoutCountWeek.AVERAGE,
            desiredWeight = DesiredWeight.KEEP
        )

        assertFailsWith<IllegalArgumentException> {
            introductionService.finishIntroduction(userId, request)
        }

        verify(exactly = 0) { userRepository.getUser(any()) }
    }

    @Test
    fun `should throw error when weight is too high`() {
        val userId = "user123"
        val request = IntroductionRequest(
            gender = Gender.MALE,
            age = 30,
            height = 180,
            weight = 501f,
            typeOfWork = TypeOfWork.MIXED,
            activityLevel = ActivityLevel.MODERATE,
            workoutCountWeek = WorkoutCountWeek.AVERAGE,
            desiredWeight = DesiredWeight.KEEP
        )

        assertFailsWith<IllegalArgumentException> {
            introductionService.finishIntroduction(userId, request)
        }

        verify(exactly = 0) { userRepository.getUser(any()) }
    }

    @Test
    fun `should throw error when user not found`() {
        val userId = "user123"
        val request = IntroductionRequest(
            gender = Gender.MALE,
            age = 30,
            height = 180,
            weight = 80f,
            typeOfWork = TypeOfWork.MIXED,
            activityLevel = ActivityLevel.MODERATE,
            workoutCountWeek = WorkoutCountWeek.AVERAGE,
            desiredWeight = DesiredWeight.KEEP
        )

        every { userRepository.getUser(userId) } returns null

        assertFailsWith<NoSuchElementException> {
            introductionService.finishIntroduction(userId, request)
        }

        verify { userRepository.getUser(userId) }
        verify(exactly = 0) { userRepository.updateUser(any()) }
    }

    @Test
    fun `should calculate nutrition values for male with weight loss goal`() {
        val userId = "user123"
        val request = IntroductionRequest(
            gender = Gender.MALE,
            age = 30,
            height = 180,
            weight = 80f,
            typeOfWork = TypeOfWork.SEDENTARY,
            activityLevel = ActivityLevel.LOW,
            workoutCountWeek = WorkoutCountWeek.NONE,
            desiredWeight = DesiredWeight.LOOSE
        )

        val existingUser = User(
            id = userId,
            email = "test@test.com",
            username = "testuser",
            nutritionValues = NutritionValues()
        )

        val expectedWeightEntry = WeightEntry(
            id = "entry123",
            userId = userId,
            weight = 80f,
            date = Clock.System.todayIn(TimeZone.currentSystemDefault()),
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        )

        every { userRepository.getUser(userId) } returns existingUser
        every { userRepository.updateUser(any()) } returns Unit
        every { weightRepository.createWeightEntry(any()) } returns expectedWeightEntry

        val result = introductionService.finishIntroduction(userId, request)

        val bmr = 10 * 80f + 6.25f * 180 - 5 * 30 + 5
        val tdee = bmr * 1.2f
        val adjustedCalories = tdee - 400
        val expectedProtein = 80f * 2f
        val expectedFat = (adjustedCalories * 0.25f) / 9f
        val expectedCarbs = (adjustedCalories - (expectedProtein * 4) - (expectedFat * 9)) / 4f

        assertEquals(adjustedCalories.toInt(), result.nutritionValues.calories)
        assertEquals(expectedProtein, result.nutritionValues.protein, 0.1f)
        assertEquals(expectedFat, result.nutritionValues.fat, 0.1f)
        assertEquals(expectedCarbs, result.nutritionValues.carbohydrates, 0.1f)
        verify { userRepository.updateUser(any()) }
        verify { weightRepository.createWeightEntry(any()) }
    }

    @Test
    fun `should calculate nutrition values for female with weight keep goal`() {
        val userId = "user123"
        val request = IntroductionRequest(
            gender = Gender.FEMALE,
            age = 25,
            height = 165,
            weight = 65f,
            typeOfWork = TypeOfWork.MIXED,
            activityLevel = ActivityLevel.MODERATE,
            workoutCountWeek = WorkoutCountWeek.AVERAGE,
            desiredWeight = DesiredWeight.KEEP
        )

        val existingUser = User(
            id = userId,
            email = "test@test.com",
            username = "testuser",
            nutritionValues = NutritionValues()
        )

        val expectedWeightEntry = WeightEntry(
            id = "entry123",
            userId = userId,
            weight = 65f,
            date = Clock.System.todayIn(TimeZone.currentSystemDefault()),
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        )

        every { userRepository.getUser(userId) } returns existingUser
        every { userRepository.updateUser(any()) } returns Unit
        every { weightRepository.createWeightEntry(any()) } returns expectedWeightEntry

        val result = introductionService.finishIntroduction(userId, request)

        val bmr = 10 * 65f + 6.25f * 165 - 5 * 25 - 161
        val activityMultiplier = 1.4f + 0.1f + 0.2f
        val tdee = bmr * activityMultiplier
        val adjustedCalories = tdee
        val expectedProtein = 65f * 2f
        val expectedFat = (adjustedCalories * 0.25f) / 9f
        val expectedCarbs = (adjustedCalories - (expectedProtein * 4) - (expectedFat * 9)) / 4f

        assertEquals(adjustedCalories.toInt(), result.nutritionValues.calories)
        assertEquals(expectedProtein, result.nutritionValues.protein, 0.1f)
        assertEquals(expectedFat, result.nutritionValues.fat, 0.1f)
        assertEquals(expectedCarbs, result.nutritionValues.carbohydrates, 0.1f)
        verify { userRepository.updateUser(any()) }
        verify { weightRepository.createWeightEntry(any()) }
    }
}
