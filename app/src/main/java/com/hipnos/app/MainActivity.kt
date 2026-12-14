package com.hipnos.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hipnos.app.ui.HipnosApp
import com.hipnos.app.ui.TemaHipnos
import java.util.Locale

class MainActivity : ComponentActivity() {
    // O app só existe em português: sem isto, o calendário e o relógio seguiriam o idioma do aparelho.
    override fun attachBaseContext(newBase: Context) {
        val portugues = Locale.forLanguageTag("pt-BR")
        Locale.setDefault(portugues)
        val configuracao = Configuration(newBase.resources.configuration).apply { setLocale(portugues) }
        super.attachBaseContext(newBase.createConfigurationContext(configuracao))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent { TemaHipnos { HipnosApp() } }
    }
}
