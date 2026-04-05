# MASTER PROMPT - Build Full Android NoteApp

## Context
You are building a complete Android NoteApp using Kotlin and Jetpack Compose.

The project structure is already created and MUST be followed EXACTLY:

com.example.noteapp
│
├── adapter/
├── model/
├── repository/
├── ui/
│   ├── auth/
│   ├── screens/
├── viewmodel/
├── utils/
├── MainActivity.kt

## Instruction (VERY IMPORTANT)

You MUST:
- Read ALL provided .md files carefully
- Combine all requirements
- DO NOT skip any feature
- DO NOT change package structure
- DO NOT rename files
- Generate FULL code for ALL files

---

## Tech Requirements

- Kotlin
- Jetpack Compose (Material3)
- MVVM Architecture
- Firebase Authentication
- Firebase Firestore
- Coroutines + Flow

---

## Functional Requirements

### Authentication
- Register
- Login
- Logout

### Notes
- Create note
- Update note
- Delete note
- View list
- View detail
- Search notes

### Security
- Each user only sees their notes

---

## Architecture Rules

- model → data class
- repository → Firebase logic
- viewmodel → business logic
- ui → only UI + state observe

---

## UI Requirements

- Clean modern UI
- Material3 design
- Responsive layout
- Loading indicator
- Error handling

---

## Navigation

- Use NavHost
- Screens:
  - LoginScreen
  - RegisterScreen
  - HomeScreen
  - AddEditScreen
  - DetailScreen

- Start: LoginScreen

---

## Coding Rules

- Use State / MutableState properly
- Use viewModelScope
- Use suspend functions
- Use Flow for realtime updates
- Handle null safety

---

## Firebase Rules

- Collection: notes
- Fields:
  - id
  - title
  - content
  - userId
  - timestamp

---

## Output Format (VERY IMPORTANT)

For EACH file:
- Show file path
- Then full code



All requirements are defined in the following files:
- model_note.md
- repository_note.md
- viewmodel_note.md
- viewmodel_auth.md
- login_screen.md
- register_screen.md
- home_screen.md
- add_edit_screen.md
- detail_screen.md
- navigation_main.md