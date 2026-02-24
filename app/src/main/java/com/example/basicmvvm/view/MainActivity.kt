package com.example.basicmvvm.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.basicmvvm.R
import com.example.basicmvvm.databinding.ActivityMainBinding
import com.example.basicmvvm.databinding.DialogAddUserBinding
import com.example.basicmvvm.viewmodel.UserViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

/**
 * MainActivity — View Layer
 * Menggabungkan Tugas 1 s/d 5:
 * Tugas 1: Delete user dengan konfirmasi dialog
 * Tugas 2: Add user form dengan validasi
 * Tugas 3: Search user dengan debounce
 * Tugas 4: Pull to refresh
 * Tugas 5: Navigasi ke UserDetailActivity
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: UserViewModel by viewModels()
    private lateinit var userAdapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupObservers()
        setupSearch()        // TUGAS 3
        setupSwipeRefresh()  // TUGAS 4
        setupFab()           // TUGAS 2
    }

    // ============ RecyclerView ============
    private fun setupRecyclerView() {
        userAdapter = UserAdapter(
            onUserClick = { user ->
                // TUGAS 5: Buka UserDetailActivity
                val intent = Intent(this, UserDetailActivity::class.java).apply {
                    putExtra("USER_ID", user.id)
                    putExtra("USER_NAME", user.name)
                    putExtra("USER_EMAIL", user.email)
                    putExtra("USER_AGE", user.age)
                }
                startActivity(intent)
            },
            onDeleteClick = { user ->
                // TUGAS 1: Panggil ViewModel
                viewModel.deleteUser(user.id)
            }
        )

        binding.recyclerView.apply {
            adapter = userAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    // ============ Observers ============
    private fun setupObservers() {

        // TUGAS 3: Gunakan filteredUsers bukan users langsung
        viewModel.filteredUsers.observe(this) { users ->
            userAdapter.submitList(users)
            binding.tvEmpty.visibility = if (users.isEmpty()) View.VISIBLE else View.GONE
            binding.recyclerView.visibility = if (users.isEmpty()) View.GONE else View.VISIBLE
        }

        // Loading
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            // TUGAS 4: hentikan animasi swipe refresh
            if (!isLoading) binding.swipeRefresh.isRefreshing = false
        }

        // Error
        viewModel.errorMessage.observe(this) { error ->
            if (!error.isNullOrEmpty()) {
                Snackbar.make(binding.root, error, Snackbar.LENGTH_LONG)
                    .setBackgroundTint(getColor(android.R.color.holo_red_dark))
                    .show()
            }
        }

        // TUGAS 1: Delete berhasil
        viewModel.deleteSuccess.observe(this) { success ->
            if (success == true) {
                Snackbar.make(binding.root, "✓ User berhasil dihapus", Snackbar.LENGTH_SHORT)
                    .setBackgroundTint(getColor(android.R.color.holo_green_dark))
                    .show()
                viewModel.resetDeleteSuccess()
            }
        }

        // TUGAS 2: Add berhasil
        viewModel.addSuccess.observe(this) { success ->
            if (success == true) {
                Snackbar.make(binding.root, "✓ User berhasil ditambahkan", Snackbar.LENGTH_SHORT)
                    .setBackgroundTint(getColor(android.R.color.holo_green_dark))
                    .show()
                viewModel.resetAddSuccess()
            }
        }

        // TUGAS 2: Validation error
        viewModel.validationError.observe(this) { error ->
            if (!error.isNullOrEmpty()) {
                Snackbar.make(binding.root, "⚠ $error", Snackbar.LENGTH_LONG)
                    .setBackgroundTint(getColor(android.R.color.holo_orange_dark))
                    .show()
                viewModel.resetValidationError()
            }
        }
    }

    // ============ TUGAS 3: Search dengan Debounce ============
    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.searchUsers(query ?: "")
                return true
            }
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.searchUsers(newText ?: "")
                return true
            }
        })
    }

    // ============ TUGAS 4: Pull to Refresh ============
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeColors(
            getColor(R.color.colorPrimary)
        )
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadUsers()
            // Clear search saat refresh
            binding.searchView.setQuery("", false)
        }
    }

    // ============ TUGAS 2: FAB Add User ============
    private fun setupFab() {
        binding.fabAddUser.setOnClickListener {
            showAddUserDialog()
        }
    }

    private fun showAddUserDialog() {
        val dialogBinding = DialogAddUserBinding.inflate(layoutInflater)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Tambah User Baru")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan", null) // null dulu supaya bisa override
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .create()

        dialog.setOnShowListener {
            val saveButton = dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)
            saveButton.setOnClickListener {
                val name = dialogBinding.etName.text.toString()
                val email = dialogBinding.etEmail.text.toString()
                val age = dialogBinding.etAge.text.toString()

                // Clear error dulu
                dialogBinding.tilName.error = null
                dialogBinding.tilEmail.error = null
                dialogBinding.tilAge.error = null

                // Validasi lokal untuk highlight field
                var isValid = true
                if (name.trim().length < 3) {
                    dialogBinding.tilName.error = "Nama minimal 3 karakter"
                    isValid = false
                }
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                    dialogBinding.tilEmail.error = "Format email tidak valid"
                    isValid = false
                }
                val ageInt = age.toIntOrNull()
                if (ageInt == null || ageInt < 18 || ageInt > 100) {
                    dialogBinding.tilAge.error = "Umur harus antara 18 dan 100"
                    isValid = false
                }

                if (isValid) {
                    viewModel.addUser(name, email, age)
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }
}
