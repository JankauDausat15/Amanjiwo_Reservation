package com.smk.amanjiwo_reservation

import android.annotation.SuppressLint
import android.content.Intent
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.smk.amanjiwo_reservation.api.RetrofitClient
// FIX: Import yang benar dan lengkap
import com.smk.amanjiwo_reservation.model.RegisterResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class Sign_up : AppCompatActivity() {

    private var isPasswordVisible = false

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)

        val borderView = findViewById<android.view.View>(R.id.borderView)
        if (borderView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(borderView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnSignUp = findViewById<Button>(R.id.btnSignUp)
        val ivTogglePassword = findViewById<ImageView>(R.id.ivTogglePassword)

        ivTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                ivTogglePassword.setImageResource(R.drawable.mata)
            } else {
                etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                ivTogglePassword.setImageResource(R.drawable.mata)
            }
            etPassword.setSelection(etPassword.text.length)
        }

        btnSignUp.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Tolong lengkapi semua data, Boss!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass.length < 6) {
                Toast.makeText(this, "Password minimal 6 karakter!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSignUp.isEnabled = false

            // FIX: Nama fungsi yang benar adalah 'registerUser' sesuai ApiService
            RetrofitClient.instance.registerUser(name, email, pass, pass)
                .enqueue(object : Callback<RegisterResponse> {
                    override fun onResponse(
                        call: Call<RegisterResponse>,
                        response: Response<RegisterResponse>
                    ) {
                        btnSignUp.isEnabled = true
                        if (response.isSuccessful) {
                            val body = response.body()
                            if (body?.status == true) {
                                Toast.makeText(this@Sign_up, "Registrasi Berhasil! Silakan Login", Toast.LENGTH_LONG).show()
                                startActivity(Intent(this@Sign_up, login::class.java))
                                finish()
                            } else {
                                Toast.makeText(this@Sign_up, body?.message ?: "Gagal Daftar", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(this@Sign_up, "Gagal: Email sudah terdaftar atau data tidak valid", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                        btnSignUp.isEnabled = true
                        Toast.makeText(this@Sign_up, "Koneksi Gagal: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }
    }
}