package com.newoether.agora.api

import java.io.IOException
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

/**
 * [HttpClient.guardCleartextCredentials] enforces the app-wide HTTPS-only policy on top of the
 * pre-existing credential guard. The policy is process-global, so each test states the policy it
 * needs explicitly and the class restores the shipped default afterwards.
 */
class HttpClientHttpsOnlyTest {

    @After fun restoreShippedDefault() {
        HttpClient.setHttpsOnly(true)
    }

    @Test fun httpsEndpointsPassWithCredentials() {
        HttpClient.setHttpsOnly(true)
        HttpClient.guardCleartextCredentials(
            "https://api.openai.com/v1/chat/completions",
            mapOf("Authorization" to "Bearer test"),
        )
    }

    @Test fun httpsOnlyRefusesCleartextToPublicHosts() {
        HttpClient.setHttpsOnly(true)
        assertThrows(IOException::class.java) {
            HttpClient.guardCleartextCredentials("http://api.example.com/v1/models", emptyMap())
        }
    }

    @Test fun httpsOnlyKeepsLoopbackReachable() {
        HttpClient.setHttpsOnly(true)
        HttpClient.guardCleartextCredentials(
            "http://127.0.0.1:11434/v1/chat/completions",
            mapOf("Authorization" to "Bearer test"),
        )
        HttpClient.guardCleartextCredentials("http://localhost:1234/v1/models", emptyMap())
    }

    @Test fun disablingHttpsOnlyRestoresCleartextAccess() {
        HttpClient.setHttpsOnly(false)
        HttpClient.guardCleartextCredentials("http://192.168.1.20:8080/v1/models", emptyMap())
    }

    @Test fun credentialGuardStillAppliesWhenHttpsOnlyIsOff() {
        HttpClient.setHttpsOnly(false)
        assertThrows(IOException::class.java) {
            HttpClient.guardCleartextCredentials(
                "http://api.example.com/v1/models",
                mapOf("Authorization" to "Bearer test"),
            )
        }
    }

    @Test fun loopbackDetectionMatchesOnlyOnDeviceAddresses() {
        listOf("localhost", "127.0.0.1", "127.8.9.10", "::1", "[::1]").forEach {
            assertTrue(it, HttpClient.isLoopbackHost(it))
        }
        listOf("192.168.1.5", "10.0.0.2", "api.openai.com", "100.64.0.1", "server.tailnet.ts.net")
            .forEach { assertFalse(it, HttpClient.isLoopbackHost(it)) }
    }
}
