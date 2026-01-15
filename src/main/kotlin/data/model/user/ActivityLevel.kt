package data.model.user

import kotlinx.serialization.Serializable

@Serializable
enum class ActivityLevel {
    LOW,
    MODERATE,
    HIGH,
}

