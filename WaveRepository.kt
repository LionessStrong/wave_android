package com.poetmari.wave.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.waveDataStore by preferencesDataStore(name = "wave_state_v2")

class WaveRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    private val stateKey = stringPreferencesKey("wave_state_json")

    val flags: List<FlagItem> by lazy {
        val raw = context.assets.open("flags.json").bufferedReader().use { it.readText() }
        json.decodeFromString<List<FlagItem>>(raw)
    }

    val stateFlow: Flow<WaveState> = context.waveDataStore.data.map { prefs ->
        val raw = prefs[stateKey]
        if (raw.isNullOrBlank()) {
            WaveState()
        } else {
            runCatching { json.decodeFromString<WaveState>(raw) }.getOrElse { WaveState() }
        }
    }

    suspend fun saveState(state: WaveState) {
        val encoded = json.encodeToString(state)
        context.waveDataStore.edit { prefs ->
            prefs[stateKey] = encoded
        }
    }

    fun exportStateJson(state: WaveState): String = json.encodeToString(state)

    fun parseImportedState(raw: String): Result<WaveState> = runCatching {
        json.decodeFromString<WaveState>(raw)
    }

    suspend fun resetAllProgress(keepSettings: AppSettings) {
        saveState(WaveState(settings = keepSettings))
    }
}
