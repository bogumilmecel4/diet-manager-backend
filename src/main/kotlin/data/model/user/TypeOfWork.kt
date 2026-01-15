package data.model.user

import kotlinx.serialization.Serializable

@Serializable
enum class TypeOfWork {
    SEDENTARY,
    MIXED,
    PHYSICAL
}

