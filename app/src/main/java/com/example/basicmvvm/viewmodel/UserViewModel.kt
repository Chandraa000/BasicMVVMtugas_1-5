package com.example.basicmvvm.viewmodel

import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.basicmvvm.data.model.User
import com.example.basicmvvm.data.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class UserViewModel : ViewModel() {

    private val repository = UserRepository()

    // ============ LiveData Utama ============
    private val _users = MutableLiveData<List<User>>()
    val users: LiveData<List<User>> = _users

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // ============ TUGAS 1: Delete ============
    private val _deleteSuccess = MutableLiveData<Boolean?>()
    val deleteSuccess: LiveData<Boolean?> = _deleteSuccess

    // ============ TUGAS 2: Add User ============
    private val _addSuccess = MutableLiveData<Boolean?>()
    val addSuccess: LiveData<Boolean?> = _addSuccess

    private val _validationError = MutableLiveData<String?>()
    val validationError: LiveData<String?> = _validationError

    // ============ TUGAS 3: Search ============
    private val _filteredUsers = MutableLiveData<List<User>>()
    val filteredUsers: LiveData<List<User>> = _filteredUsers

    private var searchJob: Job? = null

    init {
        loadUsers()
    }

    // ============ Load Users (TUGAS 4: dipanggil ulang saat pull-to-refresh) ============
    fun loadUsers() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.getUsers()
                .onSuccess {
                    _users.value = it
                    _filteredUsers.value = it
                    _isLoading.value = false
                }
                .onFailure {
                    _errorMessage.value = it.message ?: "Terjadi kesalahan"
                    _isLoading.value = false
                }
        }
    }

    // ============ TUGAS 1: Delete User ============
    fun deleteUser(userId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.deleteUser(userId)
                .onSuccess {
                    val updated = _users.value?.filter { it.id != userId } ?: emptyList()
                    _users.value = updated
                    _filteredUsers.value = updated
                    _deleteSuccess.value = true
                    _isLoading.value = false
                }
                .onFailure {
                    _errorMessage.value = it.message ?: "Gagal menghapus user"
                    _isLoading.value = false
                }
        }
    }

    fun resetDeleteSuccess() { _deleteSuccess.value = null }

    // ============ TUGAS 2: Add User dengan Validasi ============
    fun addUser(name: String, email: String, ageStr: String) {
        // Validasi nama
        if (name.trim().length < 3) {
            _validationError.value = "Nama minimal 3 karakter"
            return
        }
        // Validasi email
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _validationError.value = "Format email tidak valid"
            return
        }
        // Validasi umur
        val age = ageStr.toIntOrNull()
        if (age == null || age < 18 || age > 100) {
            _validationError.value = "Umur harus antara 18 dan 100"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val newUser = User(0, name.trim(), email.trim(), age)
            repository.addUser(newUser)
                .onSuccess {
                    // Reload data agar ID baru ikut masuk
                    repository.getUsers().onSuccess { list ->
                        _users.value = list
                        _filteredUsers.value = list
                    }
                    _addSuccess.value = true
                    _isLoading.value = false
                }
                .onFailure {
                    _errorMessage.value = it.message ?: "Gagal menambah user"
                    _isLoading.value = false
                }
        }
    }

    fun resetAddSuccess() { _addSuccess.value = null }
    fun resetValidationError() { _validationError.value = null }

    // ============ TUGAS 3: Search dengan Debounce ============
    fun searchUsers(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(500) // Debounce 500ms
            val allUsers = _users.value ?: emptyList()
            val filtered = repository.searchUsers(query, allUsers)
            _filteredUsers.value = filtered
        }
    }
}
