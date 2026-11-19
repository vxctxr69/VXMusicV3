
package com.example.vxmusic.modelo

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [CancionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class VXMusicDatabase : RoomDatabase() {

    abstract fun cancionDao(): CancionDao

    companion object {

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE canciones ADD COLUMN favorito INTEGER NOT NULL DEFAULT 0"
                )
            }
        }
    }
}
