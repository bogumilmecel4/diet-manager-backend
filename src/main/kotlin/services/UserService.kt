package services

import data.model.core.NutritionValues
import data.model.user.UpdateNutritionGoalRequest
import data.model.user.UpdateNutritionGoalResponse
import data.repository.UserRepository
import utils.extensions.roundTo1

class UserService(private val userRepository: UserRepository = UserRepository()) {

    fun updateNutritionGoal(userId: String, request: UpdateNutritionGoalRequest): UpdateNutritionGoalResponse {
        validate(request)
        
        val user = userRepository.getUser(userId)
            ?: throw NoSuchElementException("Nie znaleziono użytkownika")

        user.nutritionValues = NutritionValues(
            calories = request.nutritionValues.calories,
            carbohydrates = request.nutritionValues.carbohydrates.roundTo1(),
            protein = request.nutritionValues.protein.roundTo1(),
            fat = request.nutritionValues.fat.roundTo1()
        )
        userRepository.updateUser(user)

        return UpdateNutritionGoalResponse(user = user)
    }

    private fun validate(request: UpdateNutritionGoalRequest) {
        require(request.nutritionValues.calories >= 0) { "Kalorie nie mogą być ujemne" }
        require(request.nutritionValues.carbohydrates >= 0) { "Węglowodany nie mogą być ujemne" }
        require(request.nutritionValues.protein >= 0) { "Białko nie może być ujemne" }
        require(request.nutritionValues.fat >= 0) { "Tłuszcz nie może być ujemny" }
    }
}