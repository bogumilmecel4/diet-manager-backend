package plugins

import io.ktor.http.content.*
import io.ktor.server.application.*
import io.ktor.server.request.httpMethod
import io.ktor.server.request.uri
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import org.slf4j.LoggerFactory

private val logger = LoggerFactory.getLogger("HTTP")

private val prettyJson = Json { prettyPrint = true }

val ResponseLoggingPlugin = createApplicationPlugin(name = "ResponseLogging") {
    onCallRespond { call, body ->
        val method = call.request.httpMethod.value
        val uri = call.request.uri
        val status = call.response.status()

        val responseBody = when (body) {
            is OutgoingContent.ByteArrayContent -> body.bytes().decodeToString()
            is String -> body
            else -> runCatching {
                val serializer = serializer(body::class.java)
                prettyJson.encodeToString(serializer, body)
            }.getOrDefault(body.toString())
        }

        logger.info("<<< [$method] $uri -> $status")
        if (responseBody.isNotBlank() && responseBody != "null") {
            logger.info("<<< Body: $responseBody")
        }
    }
}

fun Application.configureResponseLogging() {
    install(ResponseLoggingPlugin)
}
