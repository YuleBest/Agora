package com.newoether.agora.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Owns the HTTPS-only transport policy.
 *
 * The policy is on by default, so a fresh install and every background entry point
 * (automation, workers, MCP transports) refuse cleartext HTTP before the settings surface
 * is even shown. Loopback hosts stay reachable because that traffic never leaves the
 * device; LAN, Tailscale and self-hosted HTTP endpoints require an explicit opt-out.
 */
class TransportSecuritySettingsStore(context: Context) {
    private val dataStore = context.dataStore

    val httpsOnly: Flow<Boolean> = dataStore.data.map { it[HTTPS_ONLY_TRANSPORT] ?: true }

    suspend fun saveHttpsOnly(enabled: Boolean) {
        dataStore.edit { it[HTTPS_ONLY_TRANSPORT] = enabled }
    }
}
