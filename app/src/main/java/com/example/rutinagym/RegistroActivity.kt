package com.example.rutinagym

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class RegistroActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val etNombre = findViewById<EditText>(R.id.etRegistroNombre)
        val etEmail = findViewById<EditText>(R.id.etRegistroEmail)
        val etPassword = findViewById<EditText>(R.id.etRegistroPassword)
        val etRepetirPassword = findViewById<EditText>(R.id.etRegistroRepetirPassword)
        val pbRegistro = findViewById<ProgressBar>(R.id.pbRegistro)
        val btnCrearCuenta = findViewById<Button>(R.id.btnCrearCuenta)
        val tvVolverALogin = findViewById<TextView>(R.id.tvVolverALogin)

        tvVolverALogin.setOnClickListener {
            finish()
        }

        btnCrearCuenta.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val repetirPassword = etRepetirPassword.text.toString()

            if (nombre.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != repetirPassword) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            pbRegistro.visibility = View.VISIBLE
            btnCrearCuenta.isEnabled = false

            // 1. Crear cuenta en Firebase Authentication
            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { resultado ->
                    val uid = resultado.user?.uid ?: return@addOnSuccessListener

                    // 2. Guardar datos del perfil en Firestore
                    val datosUsuario = hashMapOf(
                        "nombre" to nombre,
                        "email" to email,
                        "fechaRegistro" to FieldValue.serverTimestamp()
                    )

                    db.collection("usuarios").document(uid)
                        .set(datosUsuario)
                        .addOnSuccessListener {
                            pbRegistro.visibility = View.GONE
                            Toast.makeText(this, "¡Cuenta creada con éxito!", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this, MainActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                        }
                        .addOnFailureListener { e ->
                            pbRegistro.visibility = View.GONE
                            btnCrearCuenta.isEnabled = true
                            Toast.makeText(this, "Error al guardar perfil: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                }
                .addOnFailureListener { e ->
                    pbRegistro.visibility = View.GONE
                    btnCrearCuenta.isEnabled = true
                    Toast.makeText(this, "Error en el registro: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}