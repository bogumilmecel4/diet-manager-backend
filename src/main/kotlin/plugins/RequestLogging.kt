package plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.doublereceive.*
import io.ktor.server.request.*
import org.slf4j.LoggerFactory

private val logger = LoggerFactory.getLogger("HTTP")

fun Application.configureRequestLogging() {
    install(DoubleReceive)

    intercept(ApplicationCallPipeline.Monitoring) {
        val method = call.request.httpMethod.value
        val uri = call.request.uri

        val requestBody = runCatching { call.receiveText() }.getOrDefault("")

        logger.info(">>> [$method] $uri")
        if (requestBody.isNotBlank()) {
            logger.info(">>> Body: $requestBody")
        }
    }
}
