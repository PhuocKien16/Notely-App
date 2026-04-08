package com.example.noteapp.viewmodel

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteapp.model.Attachment
import com.example.noteapp.model.Note
import com.example.noteapp.repository.NoteRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface NoteUiEvent {
    data object NoteSaved : NoteUiEvent
}

class NoteViewModel(
    private val repository: NoteRepository = NoteRepository(),
) : ViewModel() {



    var notes by mutableStateOf<List<Note>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var selectedNote by mutableStateOf<Note?>(null)
        private set

    var currentUserRole by mutableStateOf("user")

    private val _uiEvent = MutableSharedFlow<NoteUiEvent>(extraBufferCapacity = 1)
    val uiEvent = _uiEvent.asSharedFlow()

    private var notesCollectJob: Job? = null

    fun loadNotes(userId: String) {
        notesCollectJob?.cancel()
        if (userId.isBlank()) {
            notes = emptyList()
            return
        }
        notesCollectJob = viewModelScope.launch {
            // Tất cả tài khoản đều xem được toàn bộ note
            // Phân quyền chỉ áp dụng cho thêm/sửa/xóa
            repository.getAllNotes()
                .catch { e ->
                    errorMessage = e.message ?: "Failed to load notes"
                    emit(emptyList())
                }
                .collect { list ->
                    notes = list.sortedByDescending { it.timestamp }
                }
        }
    }

    fun clearNotes() {
        notesCollectJob?.cancel()
        notesCollectJob = null
        notes = emptyList()
        selectedNote = null
        errorMessage = null
    }

    fun clearError() {
        errorMessage = null
    }

    fun loadNoteById(noteId: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                selectedNote = repository.getNoteById(noteId)
            } catch (e: Exception) {
                errorMessage = e.message
                selectedNote = null
            }
            isLoading = false
        }
    }

    fun clearSelectedNote() {
        selectedNote = null
    }

    fun addNote(
        title: String,
        content: String,
        selectedUri: Uri?,
        context: Context,
    ) {
        if (currentUserRole != "admin") {
            errorMessage = "Permission denied"
            return
        }
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid.isNullOrBlank()) {
            errorMessage = "Not logged in. Please sign in again."
            return
        }
        if (title.isBlank() || content.isBlank()) {
            errorMessage = "Title and content are required"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                repository.addNote(
                    Note(
                        title = title.trim(),
                        content = content.trim(),
                        userId = uid,
                    ),
                    selectedUri,
                    context.contentResolver,
                )
                _uiEvent.emit(NoteUiEvent.NoteSaved)
            } catch (e: Exception) {
                errorMessage = e.message ?: "Could not save note"
            } finally {
                isLoading = false
            }
        }
    }

    fun updateNote(
        noteId: String,
        title: String,
        content: String,
        userId: String,
        existingAttachments: List<Attachment>,
        newFileUri: Uri?,
        context: Context,
    ) {
        if (currentUserRole != "admin") {
            errorMessage = "Permission denied"
            return
        }
        if (title.isBlank() || content.isBlank()) {
            errorMessage = "Title and content are required"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                repository.updateNote(
                    Note(
                        id = noteId,
                        title = title.trim(),
                        content = content.trim(),
                        userId = userId,
                        timestamp = 0L,
                        attachments = existingAttachments,
                    ),
                    newFileUri = newFileUri,
                    resolver = newFileUri?.let { context.contentResolver },
                )
                _uiEvent.emit(NoteUiEvent.NoteSaved)
            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to update note"
            } finally {
                isLoading = false
            }
        }
    }

    fun deleteNote(noteId: String) {
        if (currentUserRole != "admin") {
            errorMessage = "Permission denied"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                repository.deleteNote(noteId)
            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to delete note"
            }
            isLoading = false
        }
    }

}
