package com.example.wardrobe_client.presentation.components

class KeyedList<T>(val items: List<T>, private val keys: List<Any>) {

    override fun equals(other: Any?): Boolean = other is KeyedList<*> && other.keys == keys

    override fun hashCode(): Int = keys.hashCode()
}

fun <T> List<T>.keyedBy(key: (T) -> Any): KeyedList<T> = KeyedList(this, map(key))
