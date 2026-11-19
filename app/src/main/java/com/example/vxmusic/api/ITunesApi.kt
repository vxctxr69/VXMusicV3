package com.example.vxmusic.api

import com.example.vxmusic.modelo.RespuestaITunes
import retrofit2.http.GET
import retrofit2.http.Query

interface ITunesApi {

    @GET("search")
    suspend fun buscarCanciones(
        @Query("term") termino: String,
        @Query("country") pais: String = "es",
        @Query("entity") tipo: String = "song",
        @Query("limit") limite: Int = 20
    ): RespuestaITunes
}