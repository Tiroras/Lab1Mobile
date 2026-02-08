package com.example.lab

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.net.toUri


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val btnTelegram = findViewById<ImageButton>(R.id.telegramButton)
        val btnVk = findViewById<ImageButton>(R.id.vkButton)
        val tvPhone = findViewById<TextView>(R.id.phoneTextView)
        val tvEmail = findViewById<TextView>(R.id.emailTextView)

        btnTelegram.setOnClickListener {
            openUri(getString(R.string.telegramUrl))
        }
        btnVk.setOnClickListener {
            openUri(getString(R.string.vkUrl))
        }
        tvPhone.setOnClickListener {
            val phone = getString(R.string.phoneString)
            openUri("tel:$phone")
        }
        tvEmail.setOnClickListener {
            val email = getString(R.string.email)
            openUri("mailto:$email")
        }
    }

    @SuppressLint("QueryPermissionsNeeded")
    private fun openUri(uri: String) {
        val intent = Intent(Intent.ACTION_VIEW, uri.toUri())
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, R.string.appLinkError, Toast.LENGTH_SHORT).show()
        }
    }
}
