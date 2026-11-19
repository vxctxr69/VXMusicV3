package com.example.vxmusic

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vxmusic.adaptador.CancionOnlineAdapter
import com.example.vxmusic.modelo.CancionOnline
import com.example.vxmusic.modelo.DatabaseProvider
import kotlinx.coroutines.launch

class FavoritosActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favoritos)

        val btnVolver = findViewById<Button>(R.id.btnVolver)
        val recyclerFavoritos = findViewById<RecyclerView>(R.id.recyclerFavoritos)

        btnVolver.setOnClickListener {
            finish()
        }

        recyclerFavoritos.layoutManager =
            LinearLayoutManager(this)

        lifecycleScope.launch {

            val dao = DatabaseProvider
                .obtenerBaseDatos(applicationContext)
                .cancionDao()

            dao.conservarFavoritosDuplicados()
            dao.eliminarDuplicados()

            val favoritosGuardados = dao.obtenerFavoritos()

            val favoritosSinDuplicados = favoritosGuardados.distinctBy {
                it.trackViewUrl ?: "${it.trackName}-${it.artistName}"
            }

            val cancionesFavoritas = favoritosSinDuplicados.map { cancion ->
                CancionOnline(
                    trackName = cancion.trackName,
                    artistName = cancion.artistName,
                    collectionName = cancion.collectionName,
                    artworkUrl100 = cancion.artworkUrl100,
                    previewUrl = cancion.previewUrl,
                    trackViewUrl = cancion.trackViewUrl,
                    favorito = cancion.favorito
                )
            }

            if (cancionesFavoritas.isEmpty()) {
                Toast.makeText(
                    this@FavoritosActivity,
                    "Todavía no tienes canciones favoritas",
                    Toast.LENGTH_LONG
                ).show()
            }

            recyclerFavoritos.adapter = CancionOnlineAdapter(
                cancionesFavoritas,
                { cancion ->
                    val intent = Intent(
                        this@FavoritosActivity,
                        DetalleCancionOnlineActivity::class.java
                    )

                    intent.putExtra("nombre", cancion.trackName)
                    intent.putExtra("artista", cancion.artistName)
                    intent.putExtra("album", cancion.collectionName)
                    intent.putExtra("portada", cancion.artworkUrl100)
                    intent.putExtra("preview", cancion.previewUrl)

                    startActivity(intent)
                },
                { cancion ->
                    cancion.favorito = !cancion.favorito

                    lifecycleScope.launch {
                        cancion.trackViewUrl?.let { url ->
                            dao.actualizarFavorito(url, cancion.favorito)
                        }

                        // Recargamos la pantalla para quitar
                        // la canción si deja de ser favorita.
                        cargarFavoritos(recyclerFavoritos)
                    }
                }
            )
        }
    }

    private suspend fun cargarFavoritos(recycler: RecyclerView) {
        val dao = DatabaseProvider
            .obtenerBaseDatos(applicationContext)
            .cancionDao()

        val favoritos = dao.obtenerFavoritos()

        val favoritosSinDuplicados = favoritos.distinctBy {
            it.trackViewUrl ?: "${it.trackName}-${it.artistName}"
        }

        val canciones = favoritosSinDuplicados.map { cancion ->
            CancionOnline(
                trackName = cancion.trackName,
                artistName = cancion.artistName,
                collectionName = cancion.collectionName,
                artworkUrl100 = cancion.artworkUrl100,
                previewUrl = cancion.previewUrl,
                trackViewUrl = cancion.trackViewUrl,
                favorito = cancion.favorito
            )
        }

        recycler.adapter = CancionOnlineAdapter(
            canciones,
            { cancion ->
                val intent = Intent(
                    this@FavoritosActivity,
                    DetalleCancionOnlineActivity::class.java
                )
                intent.putExtra("nombre", cancion.trackName)
                intent.putExtra("artista", cancion.artistName)
                intent.putExtra("album", cancion.collectionName)
                intent.putExtra("portada", cancion.artworkUrl100)
                intent.putExtra("preview", cancion.previewUrl)
                startActivity(intent)
            },
            { cancion ->
                cancion.favorito = !cancion.favorito
                lifecycleScope.launch {
                    cancion.trackViewUrl?.let { url ->
                        dao.actualizarFavorito(url, cancion.favorito)
                    }
                    cargarFavoritos(recycler)
                }
            }
        )
    }
}
