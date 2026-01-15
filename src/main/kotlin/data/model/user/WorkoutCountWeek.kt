package data.model.user

import kotlinx.serialization.Serializable

@Serializable
enum class WorkoutCountWeek {
    NONE,
    LOW,
    AVERAGE,
    HIGH,
}

