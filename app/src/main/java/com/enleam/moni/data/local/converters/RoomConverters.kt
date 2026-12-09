package com.enleam.moni.data.local.converters

import androidx.room.TypeConverter
import com.enleam.moni.domain.models.EstadoMeta
import com.enleam.moni.domain.models.TipoMovimiento
import java.time.LocalDate

class RoomConverters {

    // LocalDate a numero entero
    @TypeConverter
    fun fromLocalDate(fecha: LocalDate?): Long? {
        return fecha?.toEpochDay()
    }

    // Numero entero a LocalDate
    @TypeConverter
    fun toLocalDate(valor: Long?): LocalDate? {
        return valor?.let {
            LocalDate.ofEpochDay(it)
        }
    }

    // TipoMovimiento a String
    @TypeConverter
    fun fromTipoMovimiento(tipo: TipoMovimiento): String {
        return tipo.name
    }

    // String a TipoMovimiento
    @TypeConverter
    fun toTipoMovimiento(valor: String): TipoMovimiento {
        return TipoMovimiento.valueOf(valor)
    }

    // EstadoMeta a String
    @TypeConverter
    fun fromEstadoMeta(estado: EstadoMeta): String {
        return estado.name
    }

    // String a EstadoMeta
    @TypeConverter
    fun toEstadoMeta(valor: String): EstadoMeta {
        return EstadoMeta.valueOf(valor)
    }
}