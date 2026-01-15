package routing

import data.model.body.NewBodyMeasurementsRequest
import data.model.diary.EditDiaryEntryRequest
import data.model.diary.NewDiaryEntryRequest
import data.model.user.IntroductionRequest
import data.model.user.UpdateNutritionGoalRequest
import data.model.weight.NewWeightEntryRequest
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.datetime.LocalDate
import services.BodyMeasurementsService
import services.DiaryService
import services.IntroductionService
import services.ProductService
import services.UserService
import services.WeightService

fun Route.userRouting() {
    val introductionService = IntroductionService()
    val userService = UserService()
    val diaryService = DiaryService()
    val productService = ProductService()
    val weightService = WeightService()
    val bodyMeasurementsService = BodyMeasurementsService()

    route("/users") {
        authenticate("firebase") {
            post("/{user_id}/introduction") {
                val principal = call.principal<UserIdPrincipal>()
                    ?: throw IllegalStateException("Brak danych uwierzytelniających")

                val userId = call.parameters["user_id"]
                    ?: throw IllegalArgumentException("ID użytkownika jest wymagane")

                require(principal.name == userId) { "Brak dostępu do tego zasobu" }

                val request = call.receive<IntroductionRequest>()
                val user = introductionService.finishIntroduction(userId, request)

                call.respond(HttpStatusCode.OK, user)
            }

            put("/{user_id}/nutrition-goal") {
                val principal = call.principal<UserIdPrincipal>()
                    ?: throw IllegalStateException("Brak danych uwierzytelniających")

                val userId = call.parameters["user_id"]
                    ?: throw IllegalArgumentException("ID użytkownika jest wymagane")

                require(principal.name == userId) { "Brak dostępu do tego zasobu" }

                val request = call.receive<UpdateNutritionGoalRequest>()
                val response = userService.updateNutritionGoal(userId, request)

                call.respond(HttpStatusCode.OK, response)
            }

            post("/{user_id}/diary-entries") {
                val principal = call.principal<UserIdPrincipal>()
                    ?: throw IllegalStateException("Brak danych uwierzytelniających")

                val userId = call.parameters["user_id"]
                    ?: throw IllegalArgumentException("ID użytkownika jest wymagane")

                require(principal.name == userId) { "Brak dostępu do tego zasobu" }

                val request = call.receive<NewDiaryEntryRequest>()
                val diaryEntry = diaryService.createDiaryEntry(userId, request)

                call.respond(HttpStatusCode.Created, diaryEntry)
            }

            get("/{user_id}/diary-entries") {
                val principal = call.principal<UserIdPrincipal>()
                    ?: throw IllegalStateException("Brak danych uwierzytelniających")

                val userId = call.parameters["user_id"]
                    ?: throw IllegalArgumentException("ID użytkownika jest wymagane")

                require(principal.name == userId) { "Brak dostępu do tego zasobu" }

                val dateString = call.request.queryParameters["date"]
                    ?: throw IllegalArgumentException("Parametr date jest wymagany")

                val date = LocalDate.parse(dateString)
                val response = diaryService.getDiaryEntriesByDate(userId, date.toString())

                call.respond(HttpStatusCode.OK, response)
            }

            put("/{user_id}/diary-entries/{id}") {
                val principal = call.principal<UserIdPrincipal>()
                    ?: throw IllegalStateException("Brak danych uwierzytelniających")

                val userId = call.parameters["user_id"]
                    ?: throw IllegalArgumentException("ID użytkownika jest wymagane")

                val entryId = call.parameters["id"]
                    ?: throw IllegalArgumentException("ID wpisu jest wymagane")

                require(principal.name == userId) { "Brak dostępu do tego zasobu" }

                val request = call.receive<EditDiaryEntryRequest>()
                val diaryEntry = diaryService.updateDiaryEntry(userId, entryId, request)

                call.respond(HttpStatusCode.OK, diaryEntry)
            }

            delete("/{user_id}/diary-entries/{id}") {
                val principal = call.principal<UserIdPrincipal>()
                    ?: throw IllegalStateException("Brak danych uwierzytelniających")

                val userId = call.parameters["user_id"]
                    ?: throw IllegalArgumentException("ID użytkownika jest wymagane")

                val entryId = call.parameters["id"]
                    ?: throw IllegalArgumentException("ID wpisu jest wymagane")

                require(principal.name == userId) { "Brak dostępu do tego zasobu" }

                diaryService.deleteDiaryEntry(userId, entryId)

                call.respond(HttpStatusCode.NoContent)
            }

            get("/{user_id}/products") {
                val principal = call.principal<UserIdPrincipal>()
                    ?: throw IllegalStateException("Brak danych uwierzytelniających")

                val userId = call.parameters["user_id"]
                    ?: throw IllegalArgumentException("ID użytkownika jest wymagane")

                require(principal.name == userId) { "Brak dostępu do tego zasobu" }

                val response = productService.getUserProducts(userId)

                call.respond(HttpStatusCode.OK, response)
            }

            post("/{user_id}/weight") {
                val principal = call.principal<UserIdPrincipal>()
                    ?: throw IllegalStateException("Brak danych uwierzytelniających")

                val userId = call.parameters["user_id"]
                    ?: throw IllegalArgumentException("ID użytkownika jest wymagane")

                require(principal.name == userId) { "Brak dostępu do tego zasobu" }

                val request = call.receive<NewWeightEntryRequest>()
                val weightEntry = weightService.createWeightEntry(userId, request)

                call.respond(HttpStatusCode.Created, weightEntry)
            }

            get("/{user_id}/weight") {
                val principal = call.principal<UserIdPrincipal>()
                    ?: throw IllegalStateException("Brak danych uwierzytelniających")

                val userId = call.parameters["user_id"]
                    ?: throw IllegalArgumentException("ID użytkownika jest wymagane")

                require(principal.name == userId) { "Brak dostępu do tego zasobu" }

                val response = weightService.getWeightEntries(userId)

                call.respond(HttpStatusCode.OK, response)
            }

            post("/{user_id}/body-measurements") {
                val principal = call.principal<UserIdPrincipal>()
                    ?: throw IllegalStateException("Brak danych uwierzytelniających")

                val userId = call.parameters["user_id"]
                    ?: throw IllegalArgumentException("ID użytkownika jest wymagane")

                require(principal.name == userId) { "Brak dostępu do tego zasobu" }

                val request = call.receive<NewBodyMeasurementsRequest>()
                val bodyMeasurements = bodyMeasurementsService.createBodyMeasurements(userId, request)

                call.respond(HttpStatusCode.Created, bodyMeasurements)
            }

            get("/{user_id}/body-measurements") {
                val principal = call.principal<UserIdPrincipal>()
                    ?: throw IllegalStateException("Brak danych uwierzytelniających")

                val userId = call.parameters["user_id"]
                    ?: throw IllegalArgumentException("ID użytkownika jest wymagane")

                require(principal.name == userId) { "Brak dostępu do tego zasobu" }

                val response = bodyMeasurementsService.getBodyMeasurements(userId)

                call.respond(HttpStatusCode.OK, response)
            }
        }
    }
}
