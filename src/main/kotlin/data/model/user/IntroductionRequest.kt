package data.model.user

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IntroductionRequest(
    @SerialName("gender")
    val gender: Gender,

    @SerialName("age")
    val age: Int,

    @SerialName("height")
    val height: Int,

    @SerialName("weight")
    val weight: Float,

    @SerialName("type_of_work")
    val typeOfWork: TypeOfWork,

    @SerialName("activity_level")
    val activityLevel: ActivityLevel,

    @SerialName("workout_count_week")
    val workoutCountWeek: WorkoutCountWeek,

    @SerialName("desired_weight")
    val desiredWeight: DesiredWeight
)
