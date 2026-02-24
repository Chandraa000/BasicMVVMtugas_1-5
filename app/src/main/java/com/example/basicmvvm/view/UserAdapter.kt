package com.example.basicmvvm.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.basicmvvm.data.model.User
import com.example.basicmvvm.databinding.ItemUserBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class UserAdapter(
    private val onUserClick: (User) -> Unit,       // TUGAS 5: navigasi detail
    private val onDeleteClick: (User) -> Unit       // TUGAS 1: hapus user
) : ListAdapter<User, UserAdapter.UserViewHolder>(UserDiffCallback()) {

    inner class UserViewHolder(
        private val binding: ItemUserBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(user: User) {
            binding.tvName.text = user.name
            binding.tvEmail.text = user.email
            binding.tvAge.text = "Umur: ${user.age} tahun"
            binding.tvInitial.text = user.name.first().toString().uppercase()

            // TUGAS 5: klik item → buka detail
            binding.root.setOnClickListener { onUserClick(user) }

            // TUGAS 1: klik tombol delete → dialog konfirmasi
            binding.btnDelete.setOnClickListener {
                showDeleteConfirmationDialog(it.context, user)
            }
        }

        // TUGAS 1: AlertDialog konfirmasi hapus
        private fun showDeleteConfirmationDialog(context: Context, user: User) {
            MaterialAlertDialogBuilder(context)
                .setTitle("Hapus User")
                .setMessage("Apakah kamu yakin ingin menghapus ${user.name}?\n\nTindakan ini tidak dapat dibatalkan.")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Ya, Hapus") { dialog, _ ->
                    onDeleteClick(user)
                    dialog.dismiss()
                }
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .setCancelable(true)
                .show()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class UserDiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(oldItem: User, newItem: User) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: User, newItem: User) = oldItem == newItem
    }
}
