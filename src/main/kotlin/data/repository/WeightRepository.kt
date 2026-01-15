package data.repository

import com.google.cloud.firestore.Query
import data.Firebase
import data.model.weight.WeightEntry
import data.model.weight.WeightEntryDto
import data.model.weight.toWeightEntry

class WeightRepository {

    private val collection = Firebase.firestore.collection("weight_entries")

    fun createWeightEntry(weightEntryDto: WeightEntryDto): WeightEntry {
        val docRef = collection.document()
        weightEntryDto.id = docRef.id
        docRef.set(weightEntryDto).get()
        return weightEntryDto.toWeightEntry()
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

    fun getAllWeightEntries(userId: String): List<WeightEntry> {
        return runCatching {
            val documents = collection
                .whereEqualTo("userId", userId)
                .orderBy("date", Query.Direction.ASCENDING)
                .get()
                .get()
            documents.documents.mapNotNull { it.toObject(WeightEntryDto::class.java).toWeightEntry() }
        }.getOrDefault(emptyList())
    }
}
