package data.model.product

import com.google.cloud.Timestamp
import data.model.core.NutritionValues
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Product(
    @SerialName("id")
    val id: String,

    @SerialName("name")
    val name: String,

    @SerialName("barcode")
    val barcode: String? = null,

    @SerialName("user_id")
    val userId: String,

    @SerialName("nutrition_values")
    val nutritionValues: NutritionValues,

    @SerialName("measurement_unit")
    val measurementUnit: MeasurementUnit,

    @SerialName("created_at")
    val createdAt: LocalDateTime
)

data class ProductDto(
    var id: String = "",
    var name: String = "",
    var barcode: String? = null,
    var userId: String = "",
    var nutritionValues: NutritionValues = NutritionValues(),
    var measurementUnit: MeasurementUnit = MeasurementUnit.GRAMS,
    var createdAt: Timestamp = Timestamp.now()
)

fun ProductDto.toProduct() = Product(
    id = id,
    name = name.replaceFirstChar { it.uppercaseChar() },
    barcode = barcode,
    userId = userId,
    nutritionValues = nutritionValues,
    measurementUnit = measurementUnit,
    createdAt = createdAt.toDate().toInstant()
        .let { kotlinx.datetime.Instant.fromEpochMilliseconds(it.toEpochMilli()) }
        .toLocalDateTime(TimeZone.currentSystemDefault())
)