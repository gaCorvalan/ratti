package com.gacorvalan.ratti.ui.ahorros

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.hitosDataStore by preferencesDataStore(name = "hitos_ahorros")

private val VISTOS = stringSetPreferencesKey("vistos")
private val INICIAL = booleanPreferencesKey("inicializada")

internal suspend fun leerMemoriaHitos(context: Context): MemoriaHitos {
    val prefs = context.hitosDataStore.data.first()
    return MemoriaHitos(
        vistos = prefs[VISTOS].orEmpty(),
        inicializada = prefs[INICIAL] == true,
    )
}

internal suspend fun guardarMemoriaHitos(context: Context, memoria: MemoriaHitos) {
    context.hitosDataStore.edit { prefs ->
        prefs[VISTOS] = memoria.vistos
        prefs[INICIAL] = memoria.inicializada
    }
}
