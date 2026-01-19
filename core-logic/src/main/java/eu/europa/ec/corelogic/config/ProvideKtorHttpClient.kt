/*
 * Copyright (c) 2023 European Commission
 *
 * Licensed under the EUPL, Version 1.2 or - as soon they will be approved by the European
 * Commission - subsequent versions of the EUPL (the "Licence"); You may not use this work
 * except in compliance with the Licence.
 *
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/software/page/eupl
 *
 * Unless required by applicable law or agreed to in writing, software distributed under
 * the Licence is distributed on an "AS IS" basis, WITHOUT WARRANTIES OR CONDITIONS OF
 * ANY KIND, either express or implied. See the Licence for the specific language
 * governing permissions and limitations under the Licence.
 */

package eu.europa.ec.corelogic.config

import eu.europa.ec.businesslogic.config.ProxyConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import okhttp3.Authenticator
import okhttp3.Credentials
import java.net.InetSocketAddress
import java.net.Proxy

/**
 * Provides a Ktor HttpClient configured with OkHttp engine and optional proxy support.
 */
object ProvideKtorHttpClient {

    /**
     * Creates a Ktor HttpClient with OkHttp engine.
     *
     * @param proxyConfig Optional proxy configuration. If null or not valid, no proxy is used.
     * @param enableLogging Whether to enable HTTP logging. Default is false.
     * @return Configured HttpClient instance.
     */
    fun client(
        proxyConfig: ProxyConfig? = null,
        enableLogging: Boolean = false
    ): HttpClient {
        return HttpClient(OkHttp) {
            if (enableLogging) {
                install(Logging) {
                    level = LogLevel.ALL
                }
            }

            engine {
                // Configure proxy if enabled and valid
                if (proxyConfig != null && proxyConfig.isValid) {
                    proxy = Proxy(
                        Proxy.Type.HTTP,
                        InetSocketAddress(proxyConfig.host, proxyConfig.port)
                    )

                    // Configure proxy authentication if credentials are provided
                    if (proxyConfig.hasCredentials) {
                        config {
                            proxyAuthenticator(createProxyAuthenticator(proxyConfig))
                        }
                    }
                }
            }
        }
    }

    /**
     * Creates an authenticator for proxy authentication using Basic Auth.
     */
    private fun createProxyAuthenticator(proxyConfig: ProxyConfig): Authenticator {
        return Authenticator { _, response ->
            val credential = Credentials.basic(proxyConfig.username, proxyConfig.password)
            response.request.newBuilder()
                .header("Proxy-Authorization", credential)
                .build()
        }
    }
}
