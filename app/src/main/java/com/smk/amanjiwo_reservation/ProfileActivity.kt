package com.smk.amanjiwo_reservation

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.bumptech.glide.Glide
import de.hdodenhof.circleimageview.CircleImageView

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val sharedPref = getSharedPreferences("USER_DATA", Context.MODE_PRIVATE)

        // ── Ambil data dari SharedPreferences ──────────────────────────────
        val name          = sharedPref.getString("NAME", "-") ?: "-"
        val email         = sharedPref.getString("EMAIL", "-") ?: "-"
        val phone         = sharedPref.getString("PHONE", "-") ?: "-"
        val address       = sharedPref.getString("ADDRESS", "-") ?: "-"
        val paymentCard   = sharedPref.getString("PAYMENT_CARD", "BNI") ?: "BNI"
        val paymentEwallet= sharedPref.getString("PAYMENT_EWALLET", "BNI") ?: "BNI"
        val photoUrl      = sharedPref.getString("PHOTO_URL", "") ?: ""

        // ── Isi TextView ───────────────────────────────────────────────────
        findViewById<TextView>(R.id.tvProfileName).text    = name
        findViewById<TextView>(R.id.tvProfileEmail).text   = email
        findViewById<TextView>(R.id.tvFullName).text       = name
        findViewById<TextView>(R.id.tvEmail).text          = email
        findViewById<TextView>(R.id.tvPhone).text          = phone
        findViewById<TextView>(R.id.tvAddress).text        = address
        findViewById<TextView>(R.id.tvPaymentCard).text    = paymentCard
        findViewById<TextView>(R.id.tvPaymentEwallet).text = paymentEwallet

        // ── Load foto profil (Glide) ───────────────────────────────────────
        val ivProfilePicture = findViewById<CircleImageView>(R.id.ivProfilePicture)
        if (photoUrl.isNotEmpty()) {
            Glide.with(this)
                .load(photoUrl)
                .placeholder(R.drawable.profile)
                .error(R.drawable.profile)
                .circleCrop()
                .into(ivProfilePicture)
        }

        // ── Tombol Back ────────────────────────────────────────────────────
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // ── Tombol Logout ──────────────────────────────────────────────────
        findViewById<AppCompatButton>(R.id.btnLogout).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Apakah kamu yakin ingin logout?")
                .setPositiveButton("Ya, Logout") { _, _ ->
                    // Hapus semua data sesi
                    sharedPref.edit().clear().apply()

                    // Kembali ke halaman Login, clear back stack
                    val intent = Intent(this, login::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}