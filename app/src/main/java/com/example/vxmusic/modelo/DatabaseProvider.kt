
package com.example.vxmusic.modelo

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: VXMusicDatabase? = null

    fun obtenerBaseDatos(context: Context): VXMusicDatabase {

        return INSTANCE ?: synchronized(this) {

            val instancia = Room.databaseBuilder(
                context.applicationContext,
                VXMusicDatabase::class.java,
                "vx_music_database"
            )
                .addMigrations(VXMusicDatabase.MIGRATION_1_2)
                .build()

            INSTANCE = instancia

            instancia
        }
    }
}
