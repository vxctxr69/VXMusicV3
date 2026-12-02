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
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.FirebaseNetworkException

class LoginActivity : AppCompatActivity() {
    private lateinit var etCorreo: EditText
    private lateinit var etContrasena: EditText
    private lateinit var btnIniciarSesion: Button
    private lateinit var progressBarLogin: ProgressBar
    private lateinit var tvIrRegistro: TextView
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        if (FirebaseAuth.getInstance().currentUser != null) {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            return
        }
        auth = FirebaseAuth.getInstance()

        etCorreo = findViewById(R.id.etCorreo)
        etContrasena = findViewById(R.id.etContrasena)
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)
        progressBarLogin = findViewById(R.id.progressBarLogin)
        tvIrRegistro = findViewById(R.id.tvIrRegistro)

        tvIrRegistro.setOnClickListener {
            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }

        btnIniciarSesion.setOnClickListener {
            iniciarSesion()
        }
    }

    private fun iniciarSesion() {
        val correo = etCorreo.text.toString().trim()
        val contrasena = etContrasena.text.toString()

        if (correo.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(
                this,
                "Rellena todos los campos",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            Toast.makeText(
                this,
                "Introduce un correo electrónico válido",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        progressBarLogin.visibility = View.VISIBLE
        btnIniciarSesion.isEnabled = false

        auth.signInWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener(this) { tarea ->

                if (tarea.isSuccessful) {

                    Toast.makeText(
                        this,
                        "Inicio de sesión correcto",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)

                } else {

                    progressBarLogin.visibility = View.GONE
                    btnIniciarSesion.isEnabled = true

                    val mensaje = when (val error = tarea.exception) {

                        is FirebaseNetworkException ->
                            "No hay conexión a Internet. Comprueba tu conexión"

                        is FirebaseAuthException -> when (error.errorCode) {
                            "ERROR_INVALID_CREDENTIAL",
                            "ERROR_WRONG_PASSWORD",
                            "ERROR_USER_NOT_FOUND" ->
                                "Correo o contraseña incorrectos"

                            "ERROR_TOO_MANY_REQUESTS" ->
                                "Demasiados intentos. Prueba más tarde"

                            else ->
                                "No se pudo iniciar sesión. Inténtalo de nuevo"
                        }

                        else ->
                            "Ha ocurrido un error inesperado"
                    }

                    Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
                }
            }
    }
}