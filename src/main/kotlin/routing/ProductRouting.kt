package routing

import data.model.product.NewProductRequest
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import services.ProductService

fun Route.productRouting() {
    val productService = ProductService()

    route("/products") {
        authenticate("firebase") {
            post {
                val principal = call.principal<UserIdPrincipal>()
                    ?: throw IllegalStateException("Brak danych uwierzytelniających")

                val request = call.receive<NewProductRequest>()
                val response = productService.createProduct(principal.name, request)

                call.respond(HttpStatusCode.Created, response)
            }

            get {
                val query = call.request.queryParameters["query"]
                val barcode = call.request.queryParameters["barcode"]

                val response = productService.searchProducts(query, barcode)

                call.respond(HttpStatusCode.OK, response)
            }

            get("/{id}") {
                val productId = call.parameters["id"]
                    ?: throw IllegalArgumentException("ID produktu jest wymagane")

                val product = productService.getProduct(productId)

                call.respond(HttpStatusCode.OK, product)
            }
        }
    }
}
