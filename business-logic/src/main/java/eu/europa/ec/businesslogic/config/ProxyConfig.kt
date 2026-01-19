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

package eu.europa.ec.businesslogic.config

/**
 * Configuration for HTTP proxy with optional authentication.
 *
 * @property enabled Whether the proxy is enabled
 * @property host The proxy host address
 * @property port The proxy port number
 * @property username The proxy authentication username (optional)
 * @property password The proxy authentication password (optional)
 */
data class ProxyConfig(
    val enabled: Boolean,
    val host: String,
    val port: Int,
    val username: String,
    val password: String
) {
    /**
     * Returns true if authentication credentials are provided.
     */
    val hasCredentials: Boolean
        get() = username.isNotEmpty() && password.isNotEmpty()

    /**
     * Returns true if the proxy configuration is valid and can be used.
     */
    val isValid: Boolean
        get() = enabled && host.isNotEmpty() && port > 0
}
