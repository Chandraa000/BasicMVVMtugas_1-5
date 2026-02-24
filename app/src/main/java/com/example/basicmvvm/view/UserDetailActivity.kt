package com.example.basicmvvm.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.basicmvvm.databinding.ActivityUserDetailBinding

/**
 * TUGAS 5: UserDetailActivity
 * Menerima data user via Intent extras dan menampilkan detail lengkap.
 */
class UserDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ambil data dari Intent
        val userId   = intent.getIntExtra("USER_ID", 0)
        val userName  = intent.getStringExtra("USER_NAME") ?: "-"
        val userEmail = intent.getStringExtra("USER_EMAIL") ?: "-"
        val userAge   = intent.getIntExtra("USER_AGE", 0)

        // Tampilkan di UI
        binding.tvDetailName.text  = userName
        binding.tvDetailEmail.text = userEmail
        binding.tvDetailAge.text   = "$userAge tahun"
        binding.tvDetailId.text    = "ID: $userId"
        binding.tvInitialBig.text  = userName.first().toString().uppercase()

        // Tombol back di toolbar
        binding.btnBack.setOnClickListener {
            finish()
        }
    }
}
