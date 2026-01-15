package data.model.diary

import com.google.cloud.Timestamp
import data.model.core.NutritionValues
import data.model.product.MeasurementUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DiaryEntry(
    @SerialName("id")
    val id: String,

    @SerialName("nutrition_values")
    val nutritionValues: NutritionValues,

    @SerialName("date")
    val date: LocalDate,

    @SerialName("user_id")
    val userId: String,

    @SerialName("meal_name")
    val mealName: MealName,

    @SerialName("measurement_unit")
    val measurementUnit: MeasurementUnit,

    @SerialName("product_name")
    val productName: String,

    @SerialName("product_id")
    val productId: String,

    @SerialName("amount")
    val amount: Float,

    @SerialName("created_at")
    val createdAt: LocalDateTime
)

data class DiaryEntryDto(
    var id: String = "",
    var nutritionValues: NutritionValues = NutritionValues(),
    var date: String = "",
    var userId: String = "",
    var mealName: MealName = MealName.BREAKFAST,
    var measurementUnit: MeasurementUnit = MeasurementUnit.GRAMS,
    var productName: String = "",
    var productId: String = "",
    var amount: Float = 0f,
    var createdAt: Timestamp = Timestamp.now()
)

fun DiaryEntryDto.toDiaryEntry() = DiaryEntry(
    id = id,
    nutritionValues = nutritionValues,
    date = LocalDate.parse(date),
    userId = userId,
    mealName = mealName,
    measurementUnit = measurementUnit,
    productName = productName,
    productId = productId,
    amount = amount,
    createdAt = createdAt.toDate().toInstant()
        .let { kotlinx.datetime.Instant.fromEpochMilliseconds(it.toEpochMilli()) }
        .toLocalDateTime(TimeZone.currentSystemDefault())
)
