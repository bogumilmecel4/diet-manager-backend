package routing

import data.model.auth.LoginRequest
import data.model.auth.RegisterRequest
import data.model.auth.ValidateResponse
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import services.AuthService

fun Route.authRouting() {
    val authService = AuthService()

    route("/auth") {
        post("/register") {
            val request = call.receive<RegisterRequest>()
            val response = authService.register(request)
            call.respond(HttpStatusCode.Created, response)
        }

        post("/login") {
            val request = call.receive<LoginRequest>()
            val response = authService.login(request)
            call.respond(HttpStatusCode.OK, response)
        }

        authenticate("firebase") {
            post("/validate") {
                val principal = call.principal<UserIdPrincipal>()
                    ?: throw IllegalStateException("Brak danych uwierzytelniających")

                val user = authService.validateByUid(principal.name)
                call.respond(HttpStatusCode.OK, ValidateResponse(user = user))
            }
        }
    }
}
