package plugins

import io.ktor.server.application.*
import io.ktor.server.routing.*
import routing.authRouting
import routing.productRouting
import routing.userRouting

fun Application.configureRouting() {
    routing {
        authRouting()
        userRouting()
        productRouting()
    }
}