package com.enleam.moni

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SeguridadAndroidTest {

    private val context =
        InstrumentationRegistry
            .getInstrumentation()
            .targetContext

    @Suppress("DEPRECATION")
    private fun obtenerPermisos(): Set<String> {

        val informacion =
            context.packageManager.getPackageInfo(

                context.packageName,

                PackageManager.GET_PERMISSIONS
            )

        return informacion.requestedPermissions
            ?.toSet() ?: emptySet()
    }

    // Comprobar que las copias automaticas
    // de Android estan deshabilitadas

    @Test
    fun copiasAutomaticasDeshabilitadas() {

        val flags =
            context.applicationInfo.flags

        val permiteBackup = (
                flags and ApplicationInfo.FLAG_ALLOW_BACKUP
                ) != 0

        assertFalse(permiteBackup)
    }

    // Comprobar que Moni no solicita Internet

    @Test
    fun aplicacionNoSolicitaInternet() {

        assertFalse(

            obtenerPermisos().contains(
                "android.permission.INTERNET"
            )
        )
    }

    // Comprobar que Moni no consulta el estado de red

    @Test
    fun aplicacionNoConsultaEstadoRed() {

        assertFalse(

            obtenerPermisos().contains(
                "android.permission.ACCESS_NETWORK_STATE"
            )
        )
    }

    // Comprobar que no solicita permisos
    // generales de almacenamiento

    @Test
    fun aplicacionNoSolicitaAccesoGeneralArchivos() {

        val permisos = obtenerPermisos()

        val permisosInnecesarios = listOf(

            "android.permission.READ_EXTERNAL_STORAGE",

            "android.permission.WRITE_EXTERNAL_STORAGE",

            "android.permission.MANAGE_EXTERNAL_STORAGE"
        )

        permisosInnecesarios.forEach { permiso ->

            assertFalse(

                "Permiso innecesario: $permiso",

                permisos.contains(permiso)
            )
        }
    }

    // Comprobar que no solicita permisos sensibles

    @Test
    fun aplicacionNoSolicitaPermisosSensibles() {

        val permisos = obtenerPermisos()

        val permisosInnecesarios = listOf(

            "android.permission.CAMERA",

            "android.permission.RECORD_AUDIO",

            "android.permission.ACCESS_FINE_LOCATION",

            "android.permission.ACCESS_COARSE_LOCATION",

            "android.permission.READ_CONTACTS"
        )

        permisosInnecesarios.forEach { permiso ->

            assertFalse(

                "Permiso innecesario: $permiso",

                permisos.contains(permiso)
            )
        }
    }
}