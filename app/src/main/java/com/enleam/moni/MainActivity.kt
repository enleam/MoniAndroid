package com.enleam.moni

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.enleam.moni.ui.navigation.MoniNavigation
import com.enleam.moni.ui.theme.MoniTheme

import com.enleam.moni.ui.theme.MoniConConfiguracion
import com.enleam.moni.ui.theme.LocalConfiguracionMoni
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            MoniConConfiguracion {

                val configuracion =
                    LocalConfiguracionMoni.current.estado

                val temaOscuro = configuracion.tema
                    .resolverTemaOscuro(
                        isSystemInDarkTheme()
                    )

                SideEffect {

                    WindowCompat.getInsetsController(
                        window,
                        window.decorView
                    ).apply {

                        isAppearanceLightStatusBars =
                            !temaOscuro

                        isAppearanceLightNavigationBars =
                            !temaOscuro
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    MoniNavigation(
                        modifier = Modifier
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}