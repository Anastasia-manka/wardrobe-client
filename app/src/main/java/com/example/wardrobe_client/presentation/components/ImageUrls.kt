package com.example.wardrobe_client.presentation.components

private const val CLOUDINARY_HOST = "res.cloudinary.com"
private const val UPLOAD_SEGMENT = "/image/upload/"
private const val TRIM_TRANSFORMATION = "e_trim/"

fun String.toTrimmedImageUrl(): String {
    if (!contains(CLOUDINARY_HOST)) return this
    val segmentIndex = indexOf(UPLOAD_SEGMENT)
    if (segmentIndex < 0) return this
    val insertAt = segmentIndex + UPLOAD_SEGMENT.length
    if (startsWith(TRIM_TRANSFORMATION, insertAt)) return this
    return substring(0, insertAt) + TRIM_TRANSFORMATION + substring(insertAt)
}
