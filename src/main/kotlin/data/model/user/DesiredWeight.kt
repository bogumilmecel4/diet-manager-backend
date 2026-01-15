package data.model.user

import kotlinx.serialization.Serializable

@Serializable
enum class DesiredWeight {
    LOOSE,
    KEEP,
    GAIN
}

