package com.example.wardrobe_client.presentation.components

class ListContentState<T>(
    val isFirstLoad: Boolean,
    val isLoading: Boolean,
    val items: List<T>,
    filterKey: Any
) {
    private val key = listOf(isFirstLoad, isLoading, items.isEmpty(), filterKey)

    override fun equals(other: Any?): Boolean = other is ListContentState<*> && other.key == key

    override fun hashCode(): Int = key.hashCode()
}
