package data

import com.google.auth.oauth2.GoogleCredentials
import com.google.cloud.firestore.Firestore
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.cloud.FirestoreClient
import java.io.File
import java.io.FileInputStream

object Firebase {
    
    private var initialized = false
    
    fun initialize() {
        if (initialized) return
        
        val serviceAccountFile = findServiceAccountFile()
        val serviceAccount = FileInputStream(serviceAccountFile)
        val options = FirebaseOptions.builder()
            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
            .build()
        
        FirebaseApp.initializeApp(options)
        initialized = true
    }
    
    private fun findServiceAccountFile(): File {
        val currentDir = File(".")
        return currentDir.listFiles()
            ?.find { it.name.contains("firebase") && it.name.endsWith(".json") }
            ?: throw IllegalStateException("Nie znaleziono pliku konta serwisowego Firebase")
    }
    
    val firestore: Firestore
        get() = FirestoreClient.getFirestore()
}