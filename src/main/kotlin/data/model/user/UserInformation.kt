package data.model.user

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserInformation(
    @SerialName("activity_level")
    val activityLevel: ActivityLevel = ActivityLevel.LOW,

    @SerialName("type_of_work")
    val typeOfWork: TypeOfWork = TypeOfWork.SEDENTARY,

    @SerialName("workout_count_week")
    val workoutCountWeek: WorkoutCountWeek = WorkoutCountWeek.NONE,

    @SerialName("gender")
    val gender: Gender = Gender.MALE,

    @SerialName("initial_height")
    val initialHeight: Int = 0,

    @SerialName("initial_weight")
    val initialWeight: Float = 0f,

    @SerialName("desired_weight")
    val desiredWeight: DesiredWeight = DesiredWeight.KEEP,

    @SerialName("age")
    val age: Int = 0
)

