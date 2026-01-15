package data.repository

import data.Firebase
import data.model.user.User
import data.model.user.UserDto
import data.model.user.toUser

class UserRepository {
    
    private val collection = Firebase.firestore.collection("users")
    
    fun getUser(id: String): User? {
        return runCatching {
            val document = collection.document(id).get().get()
            document.toObject(UserDto::class.java)?.toUser()
        }.getOrNull()
    }
    
    fun createUser(user: User) {
        collection.document(user.id).set(user).get()
    }

    fun updateUser(user: User) {
        collection.document(user.id).set(user).get()
    }
}

