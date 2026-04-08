# 🎯 TASK: Implement Role-Based Access (Admin / User)

You are a senior Android developer.

Add role-based access control to the NoteApp.

---

# 🎯 GOAL

There are 2 roles:

1. USER
   - Can ONLY view notes
   - Cannot add, edit, or delete

2. ADMIN
   - Can view all notes
   - Can add notes
   - Can edit notes
   - Can delete notes

---

# 🚨 PART 1: ADD ROLE TO FIREBASE USER

## Requirements:

1. Create a "users" collection in Firestore

Each document:

```json
{
  "uid": "user_id",
  "email": "user@gmail.com",
  "role": "user" // or "admin"
}
🚨 PART 2: LOAD USER ROLE
Requirements:
After login, fetch user role from Firestore
Store role in ViewModel (e.g., currentUserRole)
🚨 PART 3: CONTROL UI BASED ON ROLE
USER:
Hide:
Add button
Edit button
Delete button
ADMIN:
Show full features
🚨 PART 4: CONTROL LOGIC (IMPORTANT)
In ViewModel / Repository:
If ADMIN:
Load ALL notes
If USER:
Load ALL notes (read-only)

BUT:

Block these actions for USER:
addNote()
updateNote()
deleteNote()
🚨 PART 5: BLOCK ACTIONS IN CODE
Requirements:

Before executing:

addNote
updateNote
deleteNote

Check:

if (role != "admin") {
    errorMessage = "Permission denied"
    return
}
🚨 PART 6: OPTIONAL UI IMPROVEMENT
Show label:
"Admin" or "User"
Admin UI can have highlighted color
🎯 FINAL RESULT

USER:

Can only view notes
Cannot modify anything

ADMIN:

Full control over notes