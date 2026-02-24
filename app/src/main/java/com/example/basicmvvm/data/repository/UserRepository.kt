package com.example.basicmvvm.data.repository

import com.example.basicmvvm.data.model.User
import kotlinx.coroutines.delay

/**
 * Repository — Single Source of Truth.
 * Mencakup semua operasi data untuk Tugas 1-5.
 */
class UserRepository {

    private val dummyUsers = mutableListOf(
        User(1, "John Doe", "john@example.com", 25),
        User(2, "Jane Smith", "jane@example.com", 28),
        User(3, "Bob Johnson", "bob@example.com", 32),
        User(4, "Alice Brown", "alice@example.com", 24),
        User(5, "Charlie Wilson", "charlie@example.com", 30),
        User(6, "Diana Prince", "diana@example.com", 27),
        User(7, "Evan Rogers", "evan@example.com", 35),
        User(8, "Fiona Green", "fiona@example.com", 22)
    )

    private var nextId = 9

    suspend fun getUsers(): Result<List<User>> {
        return try {
            delay(1500)
            Result.success(dummyUsers.toList())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // TUGAS 1: Hapus user
    suspend fun deleteUser(userId: Int): Result<Boolean> {
        return try {
            delay(1000)
            dummyUsers.removeIf { it.id == userId }
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // TUGAS 2: Tambah user baru
    suspend fun addUser(user: User): Result<Boolean> {
        return try {
            delay(800)
            val newUser = user.copy(id = nextId++)
            dummyUsers.add(newUser)
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // TUGAS 3: Cari user
    suspend fun searchUsers(query: String, allUsers: List<User>): List<User> {
        return if (query.isBlank()) {
            allUsers
        } else {
            allUsers.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.email.contains(query, ignoreCase = true)
            }
        }
    }

    // TUGAS 5: Ambil user by ID
    suspend fun getUserById(id: Int): Result<User> {
        return try {
            delay(500)
            val user = dummyUsers.find { it.id == id }
            if (user != null) Result.success(user)
            else Result.failure(Exception("User tidak ditemukan"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
