package data.model.product

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductSearchResponse(
    @SerialName("results")
    val results: List<Product>
)
