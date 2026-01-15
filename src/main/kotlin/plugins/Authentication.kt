package plugins

import com.google.firebase.auth.FirebaseAuth
import io.ktor.server.application.*
import io.ktor.server.auth.*

fun Application.configureAuthentication() {
    install(Authentication) {
        bearer("firebase") {
            authenticate { tokenCredential ->
                runCatching {
                    val decodedToken = FirebaseAuth.getInstance()
                        .verifyIdToken(tokenCredential.token)
                    UserIdPrincipal(decodedToken.uid)
                }.getOrNull()
            }
        }
    }
}