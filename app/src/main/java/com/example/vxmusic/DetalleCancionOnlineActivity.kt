package com.example.vxmusic

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import android.media.MediaPlayer
import android.widget.Toast

class DetalleCancionOnlineActivity : AppCompatActivity() {

    private var reproductor: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_cancion_online)

        val imgPortada = findViewById<ImageView>(R.id.imgDetallePortada)
        val txtNombre = findViewById<TextView>(R.id.txtDetalleNombre)
        val txtArtista = findViewById<TextView>(R.id.txtDetalleArtista)
        val txtAlbum = findViewById<TextView>(R.id.txtDetalleAlbum)

        val btnVolver = findViewById<Button>(R.id.btnVolverDetalle)

        val btnEscuchar = findViewById<Button>(R.id.btnEscucharPreview)
        val urlPreview = intent.getStringExtra("preview")

        btnEscuchar.setOnClickListener {

            if (urlPreview.isNullOrEmpty()) {
                Toast.makeText(
                    this,
                    "No hay vista previa disponible",
                    Toast.LENGTH_SHORT
                ).show()

            } else {
                try {
                    reproductor?.release()

                    reproductor = MediaPlayer().apply {
                        setDataSource(urlPreview)

                        setOnPreparedListener {
                            start()
                            btnEscuchar.text = "REPRODUCIENDO..."
                        }

                        setOnCompletionListener {
                            btnEscuchar.text = "ESCUCHAR VISTA PREVIA"
                        }

                        setOnErrorListener { _, _, _ ->
                            btnEscuchar.text = "ESCUCHAR VISTA PREVIA"
                            Toast.makeText(
                                this@DetalleCancionOnlineActivity,
                                "Error al reproducir el audio",
                                Toast.LENGTH_SHORT
                            ).show()
                            true
                        }

                        prepareAsync()
                    }

                } catch (e: Exception) {
                    Toast.makeText(
                        this,
                        "No se ha podido iniciar la reproducción",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        val nombre = intent.getStringExtra("nombre")
        val artista = intent.getStringExtra("artista")
        val album = intent.getStringExtra("album")
        val portada = intent.getStringExtra("portada")

        txtNombre.text = nombre ?: "Sin título"
        txtArtista.text = artista ?: "Artista desconocido"
        txtAlbum.text = album ?: "Álbum desconocido"

        Glide.with(this)
            .load(portada)
            .placeholder(R.drawable.ic_launcher_background)
            .error(R.drawable.ic_launcher_background)
            .into(imgPortada)

        btnVolver.setOnClickListener {
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        reproductor?.release()
        reproductor = null
    }
}
