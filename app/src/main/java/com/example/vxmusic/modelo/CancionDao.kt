package com.example.vxmusic.modelo

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete

@Dao
interface CancionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarCancion(cancion: CancionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarCanciones(canciones: List<CancionEntity>)

    @Query("SELECT * FROM canciones ORDER BY trackName ASC")
    suspend fun obtenerCanciones(): List<CancionEntity>

    @Query("SELECT * FROM canciones WHERE trackName LIKE '%' || :texto || '%' OR artistName LIKE '%' || :texto || '%'")
    suspend fun buscarCanciones(texto: String): List<CancionEntity>

    @Delete
    suspend fun eliminarCancion(cancion: CancionEntity)

    @Query("DELETE FROM canciones")
    suspend fun eliminarTodas()


    @Query("UPDATE canciones SET favorito = :favorito WHERE trackViewUrl = :url")
    suspend fun actualizarFavorito(url: String, favorito: Boolean)

    @Query("SELECT * FROM canciones WHERE favorito = 1 ORDER BY trackName ASC")
    suspend fun obtenerFavoritos(): List<CancionEntity>

    @Query("""
    UPDATE canciones
    SET favorito = 1
    WHERE id IN (
        SELECT MIN(id)
        FROM canciones
        GROUP BY COALESCE(trackViewUrl, trackName || '|' || artistName)
        HAVING MAX(favorito) = 1
    )
""")
    suspend fun conservarFavoritosDuplicados()

    @Query("""
    DELETE FROM canciones
    WHERE id NOT IN (
        SELECT MIN(id)
        FROM canciones
        GROUP BY COALESCE(trackViewUrl, trackName || '|' || artistName)
    )
""")
    suspend fun eliminarDuplicados()

}
