# File: repository/NoteRepository.kt

## Requirements
Create a repository class to handle Firestore operations.

## Functions
- getNotes(userId: String): Flow<List<Note>>
- addNote(note: Note)
- updateNote(note: Note)
- deleteNote(noteId: String)

## Rules
- Use Firebase Firestore
- Collection name: "notes"
- Filter by userId
- Use Kotlin Coroutines (suspend)
- Handle errors safely

## Architecture
- This repository will be used by NoteViewModel