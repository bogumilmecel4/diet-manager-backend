package data.repository

import data.Firebase
import data.model.product.Product
import data.model.product.ProductDto
import data.model.product.toProduct

class ProductRepository {

    private val collection = Firebase.firestore.collection("products")

    fun createProduct(productDto: ProductDto): Product {
        val docRef = collection.document()
        productDto.id = docRef.id
        docRef.set(productDto).get()
        return productDto.toProduct()
    }

    fun getProduct(id: String): Product? {
        return runCatching {
            val document = collection.document(id).get().get()
            document.toObject(ProductDto::class.java)?.toProduct()
        }.getOrNull()
    }

    fun findByBarcode(barcode: String): Product? {
        return runCatching {
            val documents = collection
                .whereEqualTo("barcode", barcode)
                .limit(1)
                .get()
                .get()
            documents.documents.firstOrNull()?.toObject(ProductDto::class.java)?.toProduct()
        }.getOrNull()
    }

    fun searchByName(query: String): List<Product> {
        val queryLower = query.lowercase()
        return runCatching {
            val documents = collection
                .whereGreaterThanOrEqualTo("name", queryLower)
                .whereLessThanOrEqualTo("name", queryLower + "\uf8ff")
                .limit(20)
                .get()
                .get()
            documents.documents.mapNotNull { it.toObject(ProductDto::class.java).toProduct() }
        }.getOrDefault(emptyList())
    }

    fun findByUserId(userId: String): List<Product> {
        return runCatching {
            val documents = collection
                .whereEqualTo("userId", userId)
                .get()
                .get()
            documents.documents.mapNotNull { it.toObject(ProductDto::class.java).toProduct() }
        }.getOrDefault(emptyList())
    }
}
