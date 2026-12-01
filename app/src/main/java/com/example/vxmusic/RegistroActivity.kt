package com.example.vxmusic

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.FirebaseNetworkException

class RegistroActivity : AppCompatActivity() {
    private lateinit var etNombre: EditText
    private lateinit var etCorreo: EditText
    private lateinit var etContrasena: EditText
    private lateinit var etRepetirContrasena: EditText
    private lateinit var btnRegistrarse: Button
    private lateinit var progressBarRegistro: ProgressBar

    private lateinit var auth: FirebaseAuth

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        etNombre = findViewById(R.id.etNombre)
        etCorreo = findViewById(R.id.etCorreo)
        etContrasena = findViewById(R.id.etContrasena)
        etRepetirContrasena = findViewById(R.id.etRepetirContrasena)

        btnRegistrarse = findViewById(R.id.btnRegistrarse)
        progressBarRegistro = findViewById(R.id.progressBarRegistro)

        val tvIrLogin = findViewById<TextView>(R.id.tvIrLogin)

        tvIrLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        btnRegistrarse.setOnClickListener {
            registrarUsuario()
        }
    }

    private fun registrarUsuario() {
        val nombre = etNombre.text.toString().trim()
        val correo = etCorreo.text.toString().trim()
        val contrasena = etContrasena.text.toString()
        val repetirContrasena = etRepetirContrasena.text.toString()

        if (nombre.isEmpty() || correo.isEmpty() ||
            contrasena.isEmpty() || repetirContrasena.isEmpty()) {

            Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            Toast.makeText(this, "Introduce un correo electrónico válido", Toast.LENGTH_SHORT).show()
            return
        }

        if (contrasena.length < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        if (contrasena != repetirContrasena) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
            return
        }

        progressBarRegistro.visibility = View.VISIBLE
        btnRegistrarse.isEnabled = false

        auth.createUserWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener(this) { tarea ->

                if (tarea.isSuccessful) {
                    val uid = auth.currentUser!!.uid

                    val datosUsuario = hashMapOf(
                        "nombre" to nombre,
                        "correo" to correo,
                        "fechaRegistro" to com.google.firebase.Timestamp.now()
                    )

                    db.collection("usuarios")
                        .document(uid)
                        .set(datosUsuario)
                        .addOnSuccessListener {

                            progressBarRegistro.visibility = View.GONE
                            btnRegistrarse.isEnabled = true

                            Toast.makeText(
                                this,
                                "Registro completado correctamente",
                                Toast.LENGTH_SHORT
                            ).show()

                            val intent = Intent(this, MainActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                        }
                        .addOnFailureListener {

                            progressBarRegistro.visibility = View.GONE
                            btnRegistrarse.isEnabled = true

                            Toast.makeText(
                                this,
                                "La cuenta se creó, pero no se pudo guardar el perfil",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                } else {
                    progressBarRegistro.visibility = View.GONE
                    btnRegistrarse.isEnabled = true

                    val mensaje = when (val error = tarea.exception) {

                        is FirebaseNetworkException ->
                            "No hay conexión a Internet. Comprueba tu conexión"

                        is FirebaseAuthException -> when (error.errorCode) {
                            "ERROR_EMAIL_ALREADY_IN_USE" ->
                                "Este correo ya tiene una cuenta"

                            "ERROR_WEAK_PASSWORD" ->
                                "La contraseña es demasiado débil"

                            "ERROR_INVALID_EMAIL" ->
                                "El correo electrónico no es válido"

                            "ERROR_TOO_MANY_REQUESTS" ->
                                "Demasiados intentos. Prueba más tarde"

                            else ->
                                "No se pudo crear la cuenta. Inténtalo de nuevo"
                        }

                        else ->
                            "Ha ocurrido un error inesperado"
                    }

                    Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
                }
            }
    }
}
