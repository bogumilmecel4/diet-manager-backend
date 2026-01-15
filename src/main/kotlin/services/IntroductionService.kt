package services

import com.google.cloud.Timestamp
import data.model.core.NutritionValues
import data.model.user.*
import data.model.weight.WeightEntryDto
import data.repository.UserRepository
import data.repository.WeightRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import utils.extensions.roundTo1

class IntroductionService(
    private val userRepository: UserRepository = UserRepository(),
    private val weightRepository: WeightRepository = WeightRepository()
) {

    fun finishIntroduction(userId: String, request: IntroductionRequest): User {
        validate(request)
        val nutritionValues = calculateNutritionValues(request)
        return updateUser(userId, request, nutritionValues)
    }

    private fun validate(request: IntroductionRequest) {
        require(request.age > 0) { "Wiek nie może być ujemny" }
        require(request.age <= 120) { "Wiek nie może przekraczać 120" }
        require(request.height > 0) { "Wzrost nie może być ujemny" }
        require(request.height <= 300) { "Wzrost nie może przekraczać 300 cm" }
        require(request.weight > 0) { "Waga nie może być ujemna" }
        require(request.weight <= 500f) { "Waga nie może przekraczać 500 kg" }
    }

    private fun calculateNutritionValues(request: IntroductionRequest): NutritionValues {
        val bmr = calculateBMR(request.gender, request.weight, request.height, request.age)
        val activityMultiplier = getActivityMultiplier(request.typeOfWork, request.activityLevel, request.workoutCountWeek)
        val tdee = bmr * activityMultiplier
        val adjustedCalories = adjustCaloriesForGoal(tdee, request.desiredWeight)

        val protein = request.weight * 2f
        val fat = (adjustedCalories * 0.25f) / 9f
        val carbohydrates = (adjustedCalories - (protein * 4) - (fat * 9)) / 4f

        return NutritionValues(
            calories = adjustedCalories.toInt(),
            carbohydrates = carbohydrates.roundTo1(),
            protein = protein.roundTo1(),
            fat = fat.roundTo1()
        )
    }

    private fun updateUser(userId: String, request: IntroductionRequest, nutritionValues: NutritionValues): User {
        val user = userRepository.getUser(userId)
            ?: throw NoSuchElementException("Nie znaleziono użytkownika")

        val userInformation = UserInformation(
            activityLevel = request.activityLevel,
            typeOfWork = request.typeOfWork,
            workoutCountWeek = request.workoutCountWeek,
            gender = request.gender,
            initialHeight = request.height,
            initialWeight = request.weight.roundTo1(),
            desiredWeight = request.desiredWeight,
            age = request.age
        )

        user.nutritionValues = nutritionValues
        user.userInformation = userInformation

        userRepository.updateUser(user)

        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val weightEntryDto = WeightEntryDto(
            userId = userId,
            weight = request.weight.roundTo1(),
            date = today.toString(),
            createdAt = Timestamp.now()
        )
        weightRepository.createWeightEntry(weightEntryDto)

        return user
    }

    private fun calculateBMR(gender: Gender, weight: Float, height: Int, age: Int): Float {
        return when (gender) {
            Gender.MALE -> 10 * weight + 6.25f * height - 5 * age + 5
            Gender.FEMALE -> 10 * weight + 6.25f * height - 5 * age - 161
        }
    }

    private fun getActivityMultiplier(
        typeOfWork: TypeOfWork,
        activityLevel: ActivityLevel,
        workoutCountWeek: WorkoutCountWeek
    ): Float {
        val workMultiplier = when (typeOfWork) {
            TypeOfWork.SEDENTARY -> 1.2f
            TypeOfWork.MIXED -> 1.4f
            TypeOfWork.PHYSICAL -> 1.6f
        }

        val activityBonus = when (activityLevel) {
            ActivityLevel.LOW -> 0f
            ActivityLevel.MODERATE -> 0.1f
            ActivityLevel.HIGH -> 0.2f
        }

        val workoutBonus = when (workoutCountWeek) {
            WorkoutCountWeek.NONE -> 0f
            WorkoutCountWeek.LOW -> 0.1f
            WorkoutCountWeek.AVERAGE -> 0.2f
            WorkoutCountWeek.HIGH -> 0.3f
        }

        return workMultiplier + activityBonus + workoutBonus
    }

    private fun adjustCaloriesForGoal(tdee: Float, desiredWeight: DesiredWeight): Float {
        return when (desiredWeight) {
            DesiredWeight.LOOSE -> tdee - 400
            DesiredWeight.KEEP -> tdee
            DesiredWeight.GAIN -> tdee + 300
        }
    }
}
