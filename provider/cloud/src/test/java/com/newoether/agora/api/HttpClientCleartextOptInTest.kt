package com.newoether.agora.api

import java.io.IOException
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

/**
 * [HttpClient.guardCleartextCredentials] refuses API credentials over cleartext HTTP to a
 * non-local host, and [HttpClient.setAllowCleartextHttp] is the explicit opt-out behind the
 * Settings switch. The flag is process-global, so every test states it and restores the shipped
 * default afterwards.
 */
class HttpClientCleartextOptInTest {

    @After fun restoreShippedDefault() {
        HttpClient.setAllowCleartextHttp(false)
    }

    @Test fun shippedDefaultStillRefusesCredentialsToPublicCleartextHosts() {
        HttpClient.setAllowCleartextHttp(false)
        assertThrows(IOException::class.java) {
            HttpClient.guardCleartextCredentials(
                "http://api.example.com/v1/models",
                mapOf("Authorization" to "Bearer test"),
            )
        }
    }

    @Test fun optInAllowsCredentialsToPublicCleartextHosts() {
        HttpClient.setAllowCleartextHttp(true)
        HttpClient.guardCleartextCredentials(
            "http://api.example.com/v1/models",
            mapOf("Authorization" to "Bearer test"),
        )
    }

    @Test fun optInAllowsLanCleartextHosts() {
        HttpClient.setAllowCleartextHttp(true)
        HttpClient.guardCleartextCredentials(
            "http://192.168.1.20:8080/v1/models",
            mapOf("x-api-key" to "test"),
        )
    }

    @Test fun localHostsStayReachableWithoutTheOptIn() {
        HttpClient.setAllowCleartextHttp(false)
        HttpClient.guardCleartextCredentials(
            "http://127.0.0.1:11434/v1/chat/completions",
            mapOf("Authorization" to "Bearer test"),
        )
        HttpClient.guardCleartextCredentials("http://localhost:1234/v1/models", emptyMap())
    }

    @Test fun httpsEndpointsNeverConsultTheOptIn() {
        HttpClient.setAllowCleartextHttp(false)
        HttpClient.guardCleartextCredentials(
            "https://api.openai.com/v1/chat/completions",
            mapOf("Authorization" to "Bearer test"),
        )
    }

    @Test fun cleartextWithoutCredentialsStillPassesOnPublicHosts() {
        HttpClient.setAllowCleartextHttp(false)
        HttpClient.guardCleartextCredentials("http://api.example.com/v1/models", emptyMap())
    }
}
