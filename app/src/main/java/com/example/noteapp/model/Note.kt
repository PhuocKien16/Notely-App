package com.example.noteapp.model

data class Attachment(
    val name: String = "",
    val url: String = "",
    val type: String = ""
)

data class Note(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val userId: String = "",
    val timestamp: Long = 0L,
    val attachments: List<Attachment> = emptyList(),
)

/** URLs suitable for image preview (list + detail). */
fun Note.imageAttachmentUrls(): List<String> = attachments.mapNotNull { att ->
    val url = att.url.trim()
    if (url.isEmpty()) return@mapNotNull null
    val isImageType = att.type.equals("image", ignoreCase = true)
    val looksLikeCloudinaryImage = url.contains("/image/upload/", ignoreCase = true)
    val looksLikeImageUrl = url.endsWith(".jpg", true) ||
        url.endsWith(".jpeg", true) ||
        url.endsWith(".png", true) ||
        url.endsWith(".webp", true) ||
        url.endsWith(".gif", true)
    if (isImageType || looksLikeCloudinaryImage || looksLikeImageUrl) url else null
}

fun Note.firstImageAttachmentUrl(): String? = imageAttachmentUrls().firstOrNull()
