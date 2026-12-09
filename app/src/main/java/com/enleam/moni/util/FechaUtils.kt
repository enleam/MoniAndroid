package com.enleam.moni.util

import java.time.LocalDate
import java.time.YearMonth

object FechaUtils {

    fun inicioMesActual(): LocalDate {
        return YearMonth.now().atDay(1)
    }

    fun inicioMesSiguiente(): LocalDate {
        return YearMonth.now()
            .plusMonths(1)
            .atDay(1)
    }

    fun inicioMes(anio: Int, mes: Int): LocalDate {
        return YearMonth.of(anio, mes)
            .atDay(1)
    }

    fun inicioMesSiguiente(
        anio: Int,
        mes: Int
    ): LocalDate {
        return YearMonth.of(anio, mes)
            .plusMonths(1)
            .atDay(1)
    }

    fun mesActual(): Int {
        return LocalDate.now().monthValue
    }

    fun anioActual(): Int {
        return LocalDate.now().year
    }
}