package data.model.product

import data.model.core.NutritionValues
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NewProductRequest(
    @SerialName("name")
    val name: String,

    @SerialName("barcode")
    val barcode: String? = null,

    @SerialName("nutrition_values")
    val nutritionValues: NutritionValues,

    @SerialName("measurement_unit")
    val measurementUnit: MeasurementUnit
)
