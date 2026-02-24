package com.example.basicmvvm.data.model

/**
 * Model class yang merepresentasikan data User.
 * Menggunakan data class Kotlin untuk auto-generate equals(), hashCode(), toString(), copy().
 * TIDAK mengandung logika bisnis — murni struktur data.
 */
data class User(
    val id: Int,
    val name: String,
    val email: String,
    val age: Int
)
