package com.enleam.moni.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.enleam.moni.data.local.converters.RoomConverters
import com.enleam.moni.data.local.dao.CategoriaDao
import com.enleam.moni.data.local.dao.MetaAhorroDao
import com.enleam.moni.data.local.dao.MovimientoDao
import com.enleam.moni.data.local.dao.PresupuestoDao
import com.enleam.moni.data.local.dao.UsuarioDao
import com.enleam.moni.data.local.entities.CategoriaEntity
import com.enleam.moni.data.local.entities.MetaAhorroEntity
import com.enleam.moni.data.local.entities.MovimientoEntity
import com.enleam.moni.data.local.entities.PresupuestoEntity
import com.enleam.moni.data.local.entities.UsuarioEntity

@Database(
    entities = [
        UsuarioEntity::class,
        CategoriaEntity::class,
        MovimientoEntity::class,
        PresupuestoEntity::class,
        MetaAhorroEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(RoomConverters::class)
abstract class MoniDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao

    abstract fun categoriaDao(): CategoriaDao

    abstract fun movimientoDao(): MovimientoDao

    abstract fun presupuestoDao(): PresupuestoDao

    abstract fun metaAhorroDao(): MetaAhorroDao

    companion object {

        private const val DATABASE_NAME = "moni_database.db"

        @Volatile
        private var INSTANCE: MoniDatabase? = null

        fun getInstance(context: Context): MoniDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MoniDatabase::class.java,
                    DATABASE_NAME
                )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}