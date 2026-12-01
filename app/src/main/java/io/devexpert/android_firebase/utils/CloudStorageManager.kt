package io.devexpert.android_firebase.utils

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ListResult
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.tasks.await

class CloudStorageManager(context: Context) {
    private val authManager = AuthManager(context)
    private val userId = authManager.getCurrentUser()?.uid

    fun getStorageReference(): StorageReference? {
        return try {
            Firebase.storage.reference.child("photos").child(userId ?: "")
        } catch (e: Exception) {
            Log.e("CloudStorageManager", "Error al obtener StorageReference: ${e.message}", e)
            null
        }
    }

    suspend fun uploadFile(fileName: String, filePath: Uri): Boolean {
        return try {
            val fileRef = getStorageReference()?.child(fileName) ?: return false
            val uploadTask = fileRef.putFile(filePath)
            uploadTask.await()
            true
        } catch (e: Exception) {
            Log.e("CloudStorageManager", "Error al subir archivo a Cloud Storage: ${e.message}", e)
            false
        }
    }

    suspend fun getUserImages(): List<String> {
        return try {
            val ref = getStorageReference() ?: return emptyList()
            val imageUrls = mutableListOf<String>()
            val listResult: ListResult = ref.listAll().await()
            for (item in listResult.items) {
                val url = item.downloadUrl.await().toString()
                imageUrls.add(url)
            }
            imageUrls
        } catch (e: Exception) {
            Log.e("CloudStorageManager", "Error al obtener imágenes de Cloud Storage: ${e.message}", e)
            emptyList()
        }
    }
}
