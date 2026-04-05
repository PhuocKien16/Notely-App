# File: viewmodel/NoteViewModel.kt

## Requirements
Connect UI with NoteRepository

## States
- notes: State<List<Note>>
- isLoading
- errorMessage

## Functions
- loadNotes(userId)
- addNote(title, content)
- updateNote(note)
- deleteNote(noteId)

## Rules
- Use viewModelScope
- Call repository functions
- Expose State for Compose UI