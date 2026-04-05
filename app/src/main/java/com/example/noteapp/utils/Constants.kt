package com.example.noteapp.utils

object Constants {
    const val NOTES_COLLECTION = "notes"

    /** Cloudinary cloud name (Dashboard → Programmable Media → Dashboard). */
    const val CLOUDINARY_CLOUD_NAME = "dpgw9oaav"

    /**
     * Upload preset name — must exist in Cloudinary and be set to **Unsigned**
     * (Settings → Upload → Upload presets → Add → Signing mode: Unsigned).
     * If you see "Upload preset not found", create/rename preset to match this value.
     */
    const val CLOUDINARY_UPLOAD_PRESET = "noteapp"
}
