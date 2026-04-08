package com.example.noteapp.repository

import android.content.ContentResolver
import android.net.Uri
import android.util.Log
import com.example.noteapp.model.Attachment
import com.example.noteapp.model.Note
import com.example.noteapp.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

private fun parseCloudinaryErrorMessage(responseBody: String): String {
    return try {
        val root = JSONObject(responseBody)
        if (root.has("error")) {
            root.getJSONObject("error").optString("message").ifBlank {
                responseBody.trim().take(280)
            }
        } else {
            responseBody.trim().take(280)
        }
    } catch (_: Exception) {
        responseBody.trim().take(280)
    }
}

class NoteRepository(
    private val db: FirebaseFirestore = FirebaseClient.firestore,
) {

    fun getNotes(userId: String): Flow<List<Note>> = callbackFlow {
        if (userId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val registration = db.collection(Constants.NOTES_COLLECTION)
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Note::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    /** Admin only: fetch ALL notes across every user account. */
    fun getAllNotes(): Flow<List<Note>> = callbackFlow {
        val registration = db.collection(Constants.NOTES_COLLECTION)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Note::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun addNote(
        note: Note,
        fileUri: Uri?,
        resolver: ContentResolver,
    ) = withContext(Dispatchers.IO) {
        val attachments = mutableListOf<Attachment>()

        if (fileUri != null) {
            val url = uploadToCloudinary(fileUri, resolver)
            attachments.add(
                Attachment(
                    name = "file",
                    url = url,
                    type = if (url.contains("image", ignoreCase = true)) "image" else "file",
                ),
            )
        }

        val doc = db.collection(Constants.NOTES_COLLECTION).document()
        val newNote = note.copy(
            id = doc.id,
            timestamp = System.currentTimeMillis(),
            attachments = attachments,
        )
        doc.set(newNote).await()
    }

    suspend fun updateNote(
        note: Note,
        newFileUri: Uri? = null,
        resolver: ContentResolver? = null,
    ) = withContext(Dispatchers.IO) {
        require(note.id.isNotBlank()) { "Note id required for update" }
        val ts = System.currentTimeMillis()

        val attachments: List<Attachment> = if (newFileUri != null && resolver != null) {
            val url = uploadToCloudinary(newFileUri, resolver)
            listOf(
                Attachment(
                    name = "file",
                    url = url,
                    type = if (url.contains("image", ignoreCase = true)) "image" else "file",
                ),
            )
        } else {
            note.attachments
        }

        val attachmentMaps = attachments.map { a ->
            mapOf(
                "name" to a.name,
                "url" to a.url,
                "type" to a.type,
            )
        }

        val data = hashMapOf<String, Any>(
            "title" to note.title.trim(),
            "content" to note.content.trim(),
            "userId" to note.userId,
            "timestamp" to ts,
            "attachments" to attachmentMaps,
        )

        db.collection(Constants.NOTES_COLLECTION).document(note.id)
            .set(data, SetOptions.merge())
            .await()
    }

    suspend fun deleteNote(noteId: String) {
        if (noteId.isBlank()) return
        db.collection(Constants.NOTES_COLLECTION).document(noteId).delete().await()
    }

    suspend fun getNoteById(noteId: String): Note? {
        if (noteId.isBlank()) return null
        return try {
            val doc = db.collection(Constants.NOTES_COLLECTION).document(noteId).get().await()
            doc.toObject(Note::class.java)?.copy(id = doc.id)
        } catch (_: Exception) {
            null
        }
    }

    private fun uploadToCloudinary(uri: Uri, resolver: ContentResolver): String {
        val cloudName = Constants.CLOUDINARY_CLOUD_NAME
        val preset = Constants.CLOUDINARY_UPLOAD_PRESET

        val mime = resolver.getType(uri) ?: "image/jpeg"
        val isImage = mime.startsWith("image/")
        val resource = if (isImage) "image" else "raw"
        val uploadUrl = "https://api.cloudinary.com/v1_1/$cloudName/$resource/upload"

        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Cannot read selected file")

        val ext = when {
            mime.contains("png") -> "png"
            mime.contains("webp") -> "webp"
            mime.contains("gif") -> "gif"
            mime.contains("jpeg") || mime.contains("jpg") -> "jpg"
            else -> if (isImage) "jpg" else "bin"
        }
        val fileName = "upload.$ext"
        val mediaType = mime.toMediaTypeOrNull()

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                fileName,
                bytes.toRequestBody(mediaType ?: "application/octet-stream".toMediaTypeOrNull()),
            )
            .addFormDataPart("upload_preset", preset)
            .build()

        val request = Request.Builder()
            .url(uploadUrl)
            .post(requestBody)
            .build()

        val client = OkHttpClient()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                Log.e("NoteRepository", "Cloudinary HTTP ${response.code}: $body")
                val detail = parseCloudinaryErrorMessage(body)
                throw IllegalStateException(
                    "Cloudinary: $detail (HTTP ${response.code}). " +
                        "Check preset \"${preset}\" is Unsigned in Cloudinary dashboard.",
                )
            }
            val secureUrl = Regex("\"secure_url\"\\s*:\\s*\"(.*?)\"")
                .find(body)
                ?.groupValues
                ?.getOrNull(1)
                ?.replace("\\/", "/")
            return secureUrl ?: throw IllegalStateException("Upload OK but no URL in response")
        }
    }

}
