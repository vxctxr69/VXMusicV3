
package com.example.vxmusic.repositorio

import com.example.vxmusic.api.ITunesApi
import com.example.vxmusic.modelo.CancionDao
import com.example.vxmusic.modelo.CancionEntity
import com.example.vxmusic.modelo.CancionOnline

data class ResultadoBusqueda(
    val canciones: List<CancionOnline>,
    val desdeCache: Boolean
)

class CancionRepository(
    private val api: ITunesApi,
    private val dao: CancionDao
) {

    suspend fun buscarCanciones(termino: String): ResultadoBusqueda {

        try {
            // 1. Consultamos las canciones en iTunes.
            val respuesta = api.buscarCanciones(termino)

            // 2. Recuperamos las canciones que ya tenemos guardadas.
            val cancionesAnteriores = dao.obtenerCanciones()
            val favoritas = cancionesAnteriores.associateBy { it.trackViewUrl }

            // 3. Convertimos los resultados de iTunes al formato de Room.

            val urlsExistentes = favoritas.keys.filterNotNull().toSet()

            val cancionesGuardadas = respuesta.results.mapNotNull { cancion ->
                val nombre = cancion.trackName
                val url = cancion.trackViewUrl

                if (nombre == null || url == null || url in urlsExistentes) {
                    null
                } else {
                    CancionEntity(
                        trackName = nombre,
                        artistName = cancion.artistName ?: "Artista desconocido",
                        collectionName = cancion.collectionName,
                        artworkUrl100 = cancion.artworkUrl100,
                        previewUrl = cancion.previewUrl,
                        trackViewUrl = url,
                        favorito = favoritas[url]?.favorito ?: false
                    )
                }
            }


            // 4. Guardamos los resultados en Room.
            dao.insertarCanciones(cancionesGuardadas)

            // 5. Conservamos el estado de favoritos en la lista.
            respuesta.results.forEach { cancion ->
                cancion.favorito =
                    favoritas[cancion.trackViewUrl]?.favorito ?: false
            }

            return ResultadoBusqueda(
                canciones = respuesta.results,
                desdeCache = false
            )

        } catch (e: Exception) {

            // 6. Si falla Internet, buscamos las canciones en Room.
            val cancionesLocales = dao.buscarCanciones(termino)

            if (cancionesLocales.isEmpty()) {
                throw e
            }

            // 7. Convertimos las canciones de Room al modelo de la aplicación.
            val cancionesOffline = cancionesLocales.map { cancion ->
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

            return ResultadoBusqueda(
                canciones = cancionesOffline,
                desdeCache = true
            )
        }
    }

    suspend fun actualizarFavorito(url: String, favorito: Boolean) {
        dao.actualizarFavorito(url, favorito)
    }

}
