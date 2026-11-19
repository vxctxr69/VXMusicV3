package com.example.vxmusic

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.vxmusic.api.RetrofitClient
import kotlinx.coroutines.launch
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vxmusic.adaptador.CancionOnlineAdapter
import com.example.vxmusic.modelo.CancionEntity
import com.example.vxmusic.modelo.CancionOnline
import com.example.vxmusic.modelo.DatabaseProvider
import androidx.lifecycle.ViewModelProvider
import com.example.vxmusic.repositorio.CancionRepository
import com.example.vxmusic.viewmodel.CancionViewModel
import com.example.vxmusic.viewmodel.CancionViewModelFactory

class ExplorarActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_explorar)

        val dao = DatabaseProvider
            .obtenerBaseDatos(applicationContext)
            .cancionDao()

        val repository = CancionRepository(
            RetrofitClient.instancia,
            dao
        )

        val factory = CancionViewModelFactory(repository)

        val viewModel = ViewModelProvider(
            this,
            factory
        )[CancionViewModel::class.java]

        lifecycleScope.launch {
            viewModel.resultado.collect { resultado ->
                if (resultado != null) {
                    if (resultado.desdeCache) {
                        Toast.makeText(
                            this@ExplorarActivity,
                            "Sin conexión. Mostrando canciones guardadas.",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        Toast.makeText(
                            this@ExplorarActivity,
                            "Canciones cargadas: ${resultado.canciones.size}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    val recyclerExplorar =
                        findViewById<RecyclerView>(R.id.recyclerExplorar)

                    recyclerExplorar.layoutManager =
                        LinearLayoutManager(this@ExplorarActivity)

                    recyclerExplorar.adapter = CancionOnlineAdapter(
                        resultado.canciones,

                        // Al pulsar una canción, abrimos sus detalles.
                        { cancion ->
                            val intent = Intent(
                                this@ExplorarActivity,
                                DetalleCancionOnlineActivity::class.java
                            )

                            intent.putExtra("nombre", cancion.trackName)
                            intent.putExtra("artista", cancion.artistName)
                            intent.putExtra("album", cancion.collectionName)
                            intent.putExtra("portada", cancion.artworkUrl100)
                            intent.putExtra("preview", cancion.previewUrl)

                            startActivity(intent)
                        },

                        // Al pulsar el botón de favorito.
                        { cancion ->
                            cancion.favorito = !cancion.favorito

                            recyclerExplorar.adapter?.notifyDataSetChanged()

                            cancion.trackViewUrl?.let { url ->
                                viewModel.actualizarFavorito(url, cancion.favorito)
                            }
                        }
                    )
                }
            }
        }

        window.setStatusBarColor(android.graphics.Color.parseColor("#121018"))
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        btnVolver.setOnClickListener {
            finish()
        }


        val editBuscar = findViewById<EditText>(R.id.editBuscar)
        val btnBuscar = findViewById<Button>(R.id.btnBuscar)
        val progreso = findViewById<ProgressBar>(R.id.progreso)

        lifecycleScope.launch {
            viewModel.cargando.collect { cargando ->
                progreso.visibility = if (cargando) View.VISIBLE else View.GONE
                btnBuscar.isEnabled = !cargando
            }
        }

        lifecycleScope.launch {
            viewModel.error.collect { mensaje ->
                if (mensaje != null) {
                    Toast.makeText(
                        this@ExplorarActivity,
                        mensaje,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        btnBuscar.setOnClickListener {
            val termino = editBuscar.text.toString().trim()

            if (termino.isEmpty()) {
                Toast.makeText(
                    this,
                    "Escribe algo para buscar",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                viewModel.buscarCanciones(termino)
            }
        }

    }
}