package data.model.product

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NewProductResponse(
    @SerialName("product")
    val product: Product
)
