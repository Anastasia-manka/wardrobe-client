package com.example.wardrobe_client.presentation.components

fun String.toYauzaCase(): String =
    if (any { it == 'у' || it == 'У' }) lowercase() else uppercase()
