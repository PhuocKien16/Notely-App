# Upgrade UI for Login & Register Screen - NoteApp

## Context
You are improving the UI of LoginScreen and RegisterScreen in an Android app using Kotlin and Jetpack Compose.

The project already has:
- AuthViewModel
- Navigation setup
- Basic UI (but ugly)

Your task is to redesign the UI to be MODERN, CLEAN, and USER-FRIENDLY.

---

## General UI Requirements

- Use Material3
- Center content vertically
- Add spacing and padding
- Rounded corners (16dp+)
- Use Card or elevated container
- Responsive for different screen sizes

---

## Logo Requirement (IMPORTANT)

- Add a logo at the top of BOTH screens
- Logo can be:
  - Image (from drawable), OR
  - Icon (Icons.Default.Note or similar)

- Size: ~80dp - 120dp
- Centered horizontally
- Add spacing below logo

---

## Login Screen UI

### Components
1. Logo (top)
2. Title: "Welcome Back"
3. Subtitle: "Login to continue"
4. Email TextField
5. Password TextField (with eye icon)
6. Login Button
7. TextButton: "Don't have an account? Register"

---

## Register Screen UI

### Components
1. Logo (same as login)
2. Title: "Create Account"
3. Subtitle: "Sign up to get started"
4. Email TextField
5. Password TextField (with eye icon)
6. Confirm Password TextField (with eye icon)
7. Register Button
8. TextButton: "Already have an account? Login"

---

## Password Field (VERY IMPORTANT)

- Add trailing icon (eye icon)
- Toggle password visibility

### Behavior
- Click icon → show/hide password
- Use state: passwordVisible (Boolean)

---

## Example Logic (must implement)

- If passwordVisible = false → mask password
- If passwordVisible = true → show text

Use:
- VisualTransformation
- PasswordVisualTransformation

---

## UI Style

- Use OutlinedTextField or TextField
- Rounded corners
- Soft colors
- Buttons full width
- Add loading indicator inside button when isLoading = true

---

## UX Enhancements

- Disable button when loading
- Show errorMessage under inputs
- Show loading spinner

---

## Compose Rules

- Use Column + Modifier.fillMaxSize()
- Use verticalArrangement = Arrangement.Center
- Use horizontalAlignment = Alignment.CenterHorizontally

---

## Output Requirement

- Rewrite BOTH files:
  - ui/auth/LoginScreen.kt
  - ui/auth/RegisterScreen.kt

- Provide FULL code for each file
- Ensure it compiles
- Use existing AuthViewModel

---

## Final Instruction

Make the UI look like a modern production app.

DO NOT explain.
ONLY output code.