package com.hipnos.app.data

import android.content.Context
import androidx.core.content.edit

/** Meta e boas-vindas são valores soltos, por isso não precisam de banco. */
class Preferencias(context: Context) {
    private val prefs = context.getSharedPreferences("hipnos", Context.MODE_PRIVATE)

    var metaMinutos: Int?
        get() = prefs.getInt(META, 0).takeIf { it > 0 }
        set(valor) = prefs.edit { putInt(META, valor ?: 0) }

    var boasVindasVistas: Boolean
        get() = prefs.getBoolean(BOAS_VINDAS, false)
        set(valor) = prefs.edit { putBoolean(BOAS_VINDAS, valor) }

    private companion object {
        const val META = "meta_minutos"
        const val BOAS_VINDAS = "boas_vindas_vistas"
    }
}
