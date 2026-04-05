package com.example.noteapp.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.noteapp.model.firstImageAttachmentUrl
import com.example.noteapp.ui.theme.LocalThemeUiController
import com.example.noteapp.viewmodel.NoteUiEvent
import com.example.noteapp.viewmodel.NoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    noteViewModel: NoteViewModel,
    noteId: String? = null,
    isEdit: Boolean = false,
    onBackPress: () -> Unit,
) {
    val context = LocalContext.current
    val themeUi = LocalThemeUiController.current

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    val corner = RoundedCornerShape(14.dp)

    var selectedUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        selectedUri = uri
    }

    LaunchedEffect(Unit) {
        noteViewModel.uiEvent.collect { event ->
            when (event) {
                NoteUiEvent.NoteSaved -> onBackPress()
            }
        }
    }

    LaunchedEffect(isEdit, noteId) {
        if (isEdit && !noteId.isNullOrBlank()) {
            noteViewModel.loadNoteById(noteId)
        } else {
            noteViewModel.clearSelectedNote()
        }
    }

    val loadedNote = noteViewModel.selectedNote

    LaunchedEffect(loadedNote, isEdit, noteId) {
        if (!isEdit) {
            title = ""
            content = ""
            return@LaunchedEffect
        }
        if (noteId != null && loadedNote != null && loadedNote.id == noteId) {
            title = loadedNote.title
            content = loadedNote.content
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEdit) "Sửa Ghi Chú" else "Ghi Chú Mới",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackPress) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = themeUi.toggleDarkTheme) {
                        Icon(
                            imageVector = if (themeUi.isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "Toggle theme",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            noteViewModel.errorMessage?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Tiêu đề ") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = corner,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = "Nội dung",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    Box(Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 200.dp)
                                .padding(end = 4.dp),
                            placeholder = { Text("Nhập nội dung…") },
                            shape = RoundedCornerShape(12.dp),
                            minLines = 6,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            ),
                        )
                        IconButton(
                            onClick = { launcher.launch("*/*") },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AttachFile,
                                contentDescription = "Attach file",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                            )
                        }
                    }

                    val previewModel: Any? = selectedUri
                        ?: loadedNote?.takeIf { isEdit }?.firstImageAttachmentUrl()
                    previewModel?.let { model ->
                        AsyncImage(
                            model = model,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp)
                                .heightIn(max = 220.dp),
                        )
                    }
                }
            }

            Button(
                onClick = {
                    noteViewModel.clearError()
                    if (isEdit && noteId != null) {
                        val base = noteViewModel.selectedNote
                        if (base != null) {
                            noteViewModel.updateNote(
                                noteId = noteId,
                                title = title,
                                content = content,
                                userId = base.userId,
                                existingAttachments = base.attachments,
                                newFileUri = selectedUri,
                                context = context,
                            )
                        }
                    } else {
                        noteViewModel.addNote(title, content, selectedUri, context)
                    }
                },
                enabled = !noteViewModel.isLoading &&
                    title.isNotBlank() &&
                    content.isNotBlank(),
                shape = corner,
                modifier = Modifier.fillMaxWidth(),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
            ) {
                if (noteViewModel.isLoading) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text("Lưu", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
