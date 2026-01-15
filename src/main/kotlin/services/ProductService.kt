package services

import com.google.cloud.Timestamp
import data.model.core.NutritionValues
import data.model.product.NewProductRequest
import data.model.product.NewProductResponse
import data.model.product.Product
import data.model.product.ProductDto
import data.model.product.ProductSearchResponse
import data.repository.ProductRepository
import utils.extensions.roundTo1
import kotlin.NoSuchElementException

class ProductService(
    private val productRepository: ProductRepository = ProductRepository()
) {

    fun createProduct(userId: String, request: NewProductRequest): NewProductResponse {
        validate(request)

        val productDto = ProductDto(
            name = request.name.lowercase(),
            barcode = request.barcode,
            userId = userId,
            nutritionValues = NutritionValues(
                calories = request.nutritionValues.calories,
                carbohydrates = request.nutritionValues.carbohydrates.roundTo1(),
                protein = request.nutritionValues.protein.roundTo1(),
                fat = request.nutritionValues.fat.roundTo1()
            ),
            measurementUnit = request.measurementUnit,
            createdAt = Timestamp.now()
        )

        val product = productRepository.createProduct(productDto)
        return NewProductResponse(product = product)
    }

    fun searchProducts(query: String?, barcode: String?): ProductSearchResponse {
        val results = when {
            barcode != null -> {
                val product = productRepository.findByBarcode(barcode)
                if (product != null) listOf(product) else emptyList()
            }
            query != null -> productRepository.searchByName(query)
            else -> emptyList()
        }
        return ProductSearchResponse(results = results)
    }

    fun getUserProducts(userId: String): ProductSearchResponse {
        val results = productRepository.findByUserId(userId)
        return ProductSearchResponse(results = results)
    }

    fun getProduct(id: String): Product {
        return productRepository.getProduct(id)
            ?: throw NoSuchElementException("Nie znaleziono produktu")
    }

    private fun validate(request: NewProductRequest) {
        require(request.name.isNotBlank()) { "Nazwa produktu nie może być pusta" }
        require(request.name.length <= 64) { "Nazwa produktu może mieć maksymalnie 64 znaki" }
        if (request.barcode != null) {
            require(request.barcode.length <= 128) { "Kod kreskowy może mieć maksymalnie 128 znaków" }
        }
        require(request.nutritionValues.calories >= 0) { "Kalorie nie mogą być ujemne" }
        require(request.nutritionValues.carbohydrates >= 0) { "Węglowodany nie mogą być ujemne" }
        require(request.nutritionValues.protein >= 0) { "Białko nie może być ujemne" }
        require(request.nutritionValues.fat >= 0) { "Tłuszcz nie może być ujemny" }
    }
}
