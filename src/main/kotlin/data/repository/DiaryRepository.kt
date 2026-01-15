package data.repository

import data.Firebase
import data.model.diary.DiaryEntry
import data.model.diary.DiaryEntryDto
import data.model.diary.toDiaryEntry

class DiaryRepository {

    private val collection = Firebase.firestore.collection("diary_entries")

    fun createDiaryEntry(diaryEntryDto: DiaryEntryDto): DiaryEntry {
        val docRef = collection.document()
        diaryEntryDto.id = docRef.id
        docRef.set(diaryEntryDto).get()
        return diaryEntryDto.toDiaryEntry()
    }

    fun findByUserIdAndDate(userId: String, date: String): List<DiaryEntry> {
        return runCatching {
            val documents = collection
                .whereEqualTo("userId", userId)
                .whereEqualTo("date", date)
                .get()
                .get()
            documents.documents.mapNotNull { it.toObject(DiaryEntryDto::class.java).toDiaryEntry() }
        }.getOrDefault(emptyList())
    }

    fun getDiaryEntry(id: String): DiaryEntry? {
        return runCatching {
            val document = collection.document(id).get().get()
            document.toObject(DiaryEntryDto::class.java)?.toDiaryEntry()
        }.getOrNull()
    }

    fun deleteDiaryEntry(id: String) {
        collection.document(id).delete().get()
    }

    fun updateDiaryEntry(id: String, diaryEntryDto: DiaryEntryDto): DiaryEntry {
        diaryEntryDto.id = id
        collection.document(id).set(diaryEntryDto).get()
        return diaryEntryDto.toDiaryEntry()
    }
}
