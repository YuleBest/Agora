package com.newoether.agora.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Owns the opt-in that lets Agora send cleartext HTTP to any host, including hosts that receive
 * API credentials.
 *
 * It is off by default, so the shipped credential guard stays in force until the user decides
 * that a plaintext endpoint is trusted. LAN, loopback and Tailscale endpoints already work
 * without it; this switch exists for public cleartext endpoints.
 */
class CleartextHttpSettingsStore(context: Context) {
    private val dataStore = context.dataStore

    val allowCleartextHttp: Flow<Boolean> =
        dataStore.data.map { it[ALLOW_CLEARTEXT_HTTP] ?: false }

    suspend fun saveAllowCleartextHttp(enabled: Boolean) {
        dataStore.edit { it[ALLOW_CLEARTEXT_HTTP] = enabled }
    }
}
