package com.example.taskmate

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if already logged in
        val sharedPrefs = getSharedPreferences("TaskMatePrefs", Context.MODE_PRIVATE)
        if (sharedPrefs.getBoolean("isLoggedIn", false)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        val etEmail = findViewById<EditText>(R.id.etLoginEmail)
        val etPassword = findViewById<EditText>(R.id.etLoginPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnDemoLogin = findViewById<Button>(R.id.btnDemoLogin)
        val btnGoToRegister = findViewById<Button>(R.id.btnGoToRegister)

        // Pre-fill last registered email if available
        val regEmail = sharedPrefs.getString("regEmail", "")
        if (!regEmail.isNullOrBlank()) {
            etEmail.setText(regEmail)
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Email dan kata sandi tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val savedRegEmail = sharedPrefs.getString("regEmail", "")
            val savedRegPassword = sharedPrefs.getString("regPassword", "")
            val savedRegName = sharedPrefs.getString("regName", "Naila Marini")

            if (!savedRegEmail.isNullOrBlank() && !savedRegPassword.isNullOrBlank()) {
                if (email.equals(savedRegEmail, ignoreCase = true) && password == savedRegPassword) {
                    saveLoginSession(savedRegEmail, savedRegName ?: "Pengguna")
                } else if (email == "naila@taskmate.app" && password == "password123") {
                    saveLoginSession("naila@taskmate.app", "Naila Marini")
                } else {
                    Toast.makeText(this, "Email atau kata sandi salah!", Toast.LENGTH_SHORT).show()
                }
            } else {
                if (email == "naila@taskmate.app" && password == "password123") {
                    saveLoginSession("naila@taskmate.app", "Naila Marini")
                } else {
                    saveLoginSession(email, "Pengguna TaskMate")
                }
            }
        }

        btnDemoLogin.setOnClickListener {
            saveLoginSession("naila@taskmate.app", "Naila Marini")
        }

        btnGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun saveLoginSession(email: String, name: String) {
        val sharedPrefs = getSharedPreferences("TaskMatePrefs", Context.MODE_PRIVATE)
        sharedPrefs.edit().apply {
            putBoolean("isLoggedIn", true)
            putString("userEmail", email)
            putString("userName", name)
            apply()
        }

        Toast.makeText(this, "Berhasil masuk. Selamat datang, $name!", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
