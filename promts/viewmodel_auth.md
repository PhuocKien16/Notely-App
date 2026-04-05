# File: viewmodel/AuthViewModel.kt

## Requirements
Handle authentication using Firebase Auth.

## States
- isLoading
- errorMessage
- isLoginSuccess

## Functions
- login(email, password)
- register(email, password)
- logout()

## Rules
- Use FirebaseAuth
- Use viewModelScope.launch
- Update UI state properly