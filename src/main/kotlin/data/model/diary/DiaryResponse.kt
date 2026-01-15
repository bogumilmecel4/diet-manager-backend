package data.model.diary

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DiaryResponse(
    @SerialName("results")
    val results: List<DiaryEntry>
)
