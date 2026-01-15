package services

import data.model.core.NutritionValues
import data.model.product.MeasurementUnit
import data.model.product.NewProductRequest
import data.model.product.NewProductResponse
import data.model.product.Product
import data.model.product.ProductSearchResponse
import data.repository.ProductRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ProductServiceTest {

    private val productRepository = mockk<ProductRepository>()
    private val productService = ProductService(productRepository)

    @Test
    fun `should create product successfully`() {
        val userId = "user123"
        val request = NewProductRequest(
            name = "Test Product",
            barcode = "123456789",
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30.67f, protein = 10.34f, fat = 5.89f),
            measurementUnit = MeasurementUnit.GRAMS
        )

        val expectedProduct = Product(
            id = "product123",
            name = "test product",
            barcode = "123456789",
            userId = userId,
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30.7f, protein = 10.3f, fat = 5.9f),
            measurementUnit = MeasurementUnit.GRAMS,
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        )

        every { productRepository.createProduct(any()) } returns expectedProduct

        val result = productService.createProduct(userId, request)

        assertEquals(NewProductResponse(product = expectedProduct), result)
        verify { productRepository.createProduct(any()) }
    }

    @Test
    fun `should throw error when product name is blank`() {
        val userId = "user123"
        
        val requestEmpty = NewProductRequest(
            name = "",
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30f, protein = 10f, fat = 5f),
            measurementUnit = MeasurementUnit.GRAMS
        )

        assertFailsWith<IllegalArgumentException> {
            productService.createProduct(userId, requestEmpty)
        }

        val requestBlank = NewProductRequest(
            name = "   ",
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30f, protein = 10f, fat = 5f),
            measurementUnit = MeasurementUnit.GRAMS
        )

        assertFailsWith<IllegalArgumentException> {
            productService.createProduct(userId, requestBlank)
        }

        verify(exactly = 0) { productRepository.createProduct(any()) }
    }

    @Test
    fun `should throw error when product name is too long`() {
        val userId = "user123"
        val request = NewProductRequest(
            name = "a".repeat(65),
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30f, protein = 10f, fat = 5f),
            measurementUnit = MeasurementUnit.GRAMS
        )

        assertFailsWith<IllegalArgumentException> {
            productService.createProduct(userId, request)
        }

        verify(exactly = 0) { productRepository.createProduct(any()) }
    }

    @Test
    fun `should throw error when calories are negative`() {
        val userId = "user123"
        val request = NewProductRequest(
            name = "Test Product",
            nutritionValues = NutritionValues(calories = -1, carbohydrates = 30f, protein = 10f, fat = 5f),
            measurementUnit = MeasurementUnit.GRAMS
        )

        assertFailsWith<IllegalArgumentException> {
            productService.createProduct(userId, request)
        }

        verify(exactly = 0) { productRepository.createProduct(any()) }
    }

    @Test
    fun `should throw error when carbohydrates are negative`() {
        val userId = "user123"
        val request = NewProductRequest(
            name = "Test Product",
            nutritionValues = NutritionValues(calories = 200, carbohydrates = -1f, protein = 10f, fat = 5f),
            measurementUnit = MeasurementUnit.GRAMS
        )

        assertFailsWith<IllegalArgumentException> {
            productService.createProduct(userId, request)
        }

        verify(exactly = 0) { productRepository.createProduct(any()) }
    }

    @Test
    fun `should throw error when protein is negative`() {
        val userId = "user123"
        val request = NewProductRequest(
            name = "Test Product",
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30f, protein = -1f, fat = 5f),
            measurementUnit = MeasurementUnit.GRAMS
        )

        assertFailsWith<IllegalArgumentException> {
            productService.createProduct(userId, request)
        }

        verify(exactly = 0) { productRepository.createProduct(any()) }
    }

    @Test
    fun `should throw error when fat is negative`() {
        val userId = "user123"
        val request = NewProductRequest(
            name = "Test Product",
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30f, protein = 10f, fat = -1f),
            measurementUnit = MeasurementUnit.GRAMS
        )

        assertFailsWith<IllegalArgumentException> {
            productService.createProduct(userId, request)
        }

        verify(exactly = 0) { productRepository.createProduct(any()) }
    }

    @Test
    fun `should search products by query`() {
        val query = "test"
        val products = listOf(
            Product(
                id = "product1",
                name = "Test Product 1",
                userId = "user123",
                nutritionValues = NutritionValues(),
                measurementUnit = MeasurementUnit.GRAMS,
                createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            )
        )

        every { productRepository.searchByName(query) } returns products

        val result = productService.searchProducts(query, null)

        assertEquals(ProductSearchResponse(results = products), result)
        verify { productRepository.searchByName(query) }
    }

    @Test
    fun `should search products by barcode`() {
        val barcode = "123456789"
        val product = Product(
            id = "product1",
            name = "Test Product",
            barcode = barcode,
            userId = "user123",
            nutritionValues = NutritionValues(),
            measurementUnit = MeasurementUnit.GRAMS,
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        )

        every { productRepository.findByBarcode(barcode) } returns product

        val result = productService.searchProducts(null, barcode)

        assertEquals(ProductSearchResponse(results = listOf(product)), result)
        verify { productRepository.findByBarcode(barcode) }
    }

    @Test
    fun `should return empty list when barcode not found`() {
        val barcode = "123456789"

        every { productRepository.findByBarcode(barcode) } returns null

        val result = productService.searchProducts(null, barcode)

        assertEquals(ProductSearchResponse(results = emptyList()), result)
        verify { productRepository.findByBarcode(barcode) }
    }

    @Test
    fun `should return empty list when no query or barcode provided`() {
        val result = productService.searchProducts(null, null)

        assertEquals(ProductSearchResponse(results = emptyList()), result)
        verify(exactly = 0) { productRepository.searchByName(any()) }
        verify(exactly = 0) { productRepository.findByBarcode(any()) }
    }

    @Test
    fun `should return user products`() {
        val userId = "user123"
        val products = listOf(
            Product(
                id = "product1",
                name = "Product 1",
                userId = userId,
                nutritionValues = NutritionValues(),
                measurementUnit = MeasurementUnit.GRAMS,
                createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            )
        )

        every { productRepository.findByUserId(userId) } returns products

        val result = productService.getUserProducts(userId)

        assertEquals(ProductSearchResponse(results = products), result)
        verify { productRepository.findByUserId(userId) }
    }

    @Test
    fun `should throw error when barcode is too long`() {
        val userId = "user123"
        val request = NewProductRequest(
            name = "Test Product",
            barcode = "a".repeat(129),
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30f, protein = 10f, fat = 5f),
            measurementUnit = MeasurementUnit.GRAMS
        )

        assertFailsWith<IllegalArgumentException> {
            productService.createProduct(userId, request)
        }

        verify(exactly = 0) { productRepository.createProduct(any()) }
    }

    @Test
    fun `should get product by id successfully`() {
        val productId = "product123"
        val product = Product(
            id = productId,
            name = "Test Product",
            userId = "user123",
            nutritionValues = NutritionValues(calories = 200, carbohydrates = 30f, protein = 10f, fat = 5f),
            measurementUnit = MeasurementUnit.GRAMS,
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        )

        every { productRepository.getProduct(productId) } returns product

        val result = productService.getProduct(productId)

        assertEquals(product, result)
        verify { productRepository.getProduct(productId) }
    }

    @Test
    fun `should throw error when product not found by id`() {
        val productId = "product123"

        every { productRepository.getProduct(productId) } returns null

        assertFailsWith<NoSuchElementException> {
            productService.getProduct(productId)
        }

        verify { productRepository.getProduct(productId) }
    }
}
