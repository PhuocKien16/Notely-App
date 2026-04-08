package com.example.noteapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.noteapp.adapter.NoteListItem
import com.example.noteapp.ui.theme.LocalThemeUiController
import com.example.noteapp.viewmodel.AuthViewModel
import com.example.noteapp.viewmodel.NoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    noteViewModel: NoteViewModel,
    authViewModel: AuthViewModel,
    onNavigateToAddNote: () -> Unit,
    onNavigateToDetailNote: (String) -> Unit,
    onLogout: () -> Unit,
) {
    val themeUi = LocalThemeUiController.current
    val userId = authViewModel.currentUser?.uid.orEmpty()
    // Dùng role từ AuthViewModel (được load từ Firestore sau khi đăng nhập)
    val role = authViewModel.currentUserRole
    val isAdmin = role == "admin"

    // Đồng bộ role sang NoteViewModel rồi mới load notes
    LaunchedEffect(userId, role) {
        if (userId.isNotEmpty()) {
            noteViewModel.currentUserRole = role
            noteViewModel.loadNotes(userId)
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    val filteredNotes by remember(noteViewModel.notes, searchQuery) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) noteViewModel.notes
            else noteViewModel.notes.filter { n ->
                n.title.lowercase().contains(q) || n.content.lowercase().contains(q)
            }
        }
    }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var noteIdToDelete by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Ghi Chú",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                },
                actions = {
                    // Role badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isAdmin)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.padding(end = 4.dp),
                    ) {
                        Text(
                            text = if (isAdmin) "Admin" else "User",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isAdmin)
                                MaterialTheme.colorScheme.onPrimaryContainer
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    IconButton(onClick = themeUi.toggleDarkTheme) {
                        Icon(
                            imageVector = if (themeUi.isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "Toggle theme",
                        )
                    }
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Log out",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        floatingActionButton = {
            // Only admins can add notes
            if (isAdmin) {
                FloatingActionButton(
                    onClick = onNavigateToAddNote,
                    modifier = Modifier.size(60.dp),
                    shape = RoundedCornerShape(18.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add note",
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .padding(horizontal = 22.dp, vertical = 16.dp),
                placeholder = { Text("Tìm Kiếm", style = MaterialTheme.typography.bodyLarge) },
                textStyle = MaterialTheme.typography.bodyLarge,
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
            )

            noteViewModel.errorMessage?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 6.dp),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f, fill = true),
            ) {
                when {
                    noteViewModel.isLoading && noteViewModel.notes.isEmpty() -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                    filteredNotes.isEmpty() -> {
                        Text(
                            text = if (searchQuery.isNotBlank()) "No notes match your search"
                            else "No notes yet. Tap + to add one.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(32.dp),
                        )
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            items(filteredNotes, key = { it.id }) { note ->
                                NoteListItem(
                                    note = note,
                                    onClick = { onNavigateToDetailNote(note.id) },
                                    onLongClick = {
                                        // Long-press quick-delete only available to admins
                                        if (isAdmin) {
                                            noteIdToDelete = note.id
                                            showDeleteDialog = true
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog && noteIdToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                noteIdToDelete = null
            },
            title = { Text("Xóa Ghi chú") },
            text = { Text("Bạn có muốn xóa ghi chú này?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        noteIdToDelete?.let { noteViewModel.deleteNote(it) }
                        showDeleteDialog = false
                        noteIdToDelete = null
                    },
                ) {
                    Text("Xóa", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        noteIdToDelete = null
                    },
                ) {
                    Text("Hủy")
                }
            },
        )
    }
}
