package com.example.vxmusic.modelo

data class RespuestaITunes(
    val resultCount: Int,
    val results: List<CancionOnline>
)