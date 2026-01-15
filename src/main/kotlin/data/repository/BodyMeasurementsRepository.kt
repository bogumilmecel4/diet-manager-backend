package data.repository

import com.google.cloud.firestore.Query
import data.Firebase
import data.model.body.BodyMeasurements
import data.model.body.BodyMeasurementsDto
import data.model.body.toBodyMeasurements

class BodyMeasurementsRepository {

    private val collection = Firebase.firestore.collection("body_measurements")

    fun createBodyMeasurements(bodyMeasurementsDto: BodyMeasurementsDto): BodyMeasurements {
        val docRef = collection.document()
        bodyMeasurementsDto.id = docRef.id
        docRef.set(bodyMeasurementsDto).get()
        return bodyMeasurementsDto.toBodyMeasurements()
    }

    fun existsByUserIdAndDate(userId: String, date: String): Boolean {
        return runCatching {
            val documents = collection
                .whereEqualTo("userId", userId)
                .whereEqualTo("date", date)
                .limit(1)
                .get()
                .get()
            !documents.isEmpty
        }.getOrDefault(false)
    }

    fun getAllBodyMeasurements(userId: String): List<BodyMeasurements> {
        return runCatching {
            val documents = collection
                .whereEqualTo("userId", userId)
                .orderBy("date", Query.Direction.ASCENDING)
                .get()
                .get()
            documents.documents.mapNotNull { it.toObject(BodyMeasurementsDto::class.java).toBodyMeasurements() }
        }.onFailure { println(it.message) }.getOrDefault(emptyList())
    }
}
