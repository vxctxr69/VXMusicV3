package com.example.vxmusic.modelo

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "canciones")
data class CancionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val trackName: String,
    val artistName: String,
    val collectionName: String?,
    val artworkUrl100: String?,
    val previewUrl: String?,
    val trackViewUrl: String?,
    val favorito: Boolean = false
)
