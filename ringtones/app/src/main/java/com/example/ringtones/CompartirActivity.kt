package com.example.ringtones

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CompartirActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_compartir)

        val nombreAudio = intent.getStringExtra("NOMBRE_AUDIO") ?: "Audio desconocido"

        val btnWhatsApp = findViewById<LinearLayout>(R.id.btnWhatsApp)
        val btnFacebook = findViewById<LinearLayout>(R.id.btnFacebook)
        val btnInstagram = findViewById<LinearLayout>(R.id.btnInstagram)
        val btnCorreo = findViewById<LinearLayout>(R.id.btnCorreo)

        // Al hacer clic en cualquier botón, abrimos la app Y mostramos la alerta de punto
        btnWhatsApp.setOnClickListener {
            abrirApp("com.whatsapp", nombreAudio)
            mostrarAlertaPunto()
        }

        btnFacebook.setOnClickListener {
            abrirApp("com.facebook.katana", nombreAudio)
            mostrarAlertaPunto()
        }

        btnInstagram.setOnClickListener {
            abrirApp("com.instagram.android", nombreAudio)
            mostrarAlertaPunto()
        }

        btnCorreo.setOnClickListener {
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_SUBJECT, "Te comparto un ringtone")
                putExtra(Intent.EXTRA_TEXT, "¡Escucha este tono: $nombreAudio!")
            }
            try {
                startActivity(Intent.createChooser(emailIntent, "Enviar correo con..."))
                mostrarAlertaPunto() // Mostramos la alerta también para correo
            } catch (e: Exception) {
                Toast.makeText(this, "No hay app de correo instalada", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Función para abrir apps (igual que antes)
    private fun abrirApp(packageName: String, nombreAudio: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "¡Escucha este tono: $nombreAudio!")
            setPackage(packageName)
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            // Si la app no está instalada, igual mostramos la alerta para no romper el flujo
        }
    }

    // NUEVA FUNCIÓN: Muestra la ventana de "¡Felicidades!"
    private fun mostrarAlertaPunto() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("¡FELICIDADES!")
        builder.setMessage("¡Has ganado un punto!")
        builder.setPositiveButton("ACEPTAR") { dialog, _ ->
            dialog.dismiss() // Cierra la ventana
        }
        builder.setNegativeButton("CANCELAR") { dialog, _ ->
            dialog.dismiss() // Cierra la ventana
        }
        val dialog = builder.create()
        dialog.show()
    }
}