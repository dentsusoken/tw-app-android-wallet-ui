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

import eu.europa.ec.businesslogic.BuildConfig
import eu.europa.ec.eudi.rqesui.infrastructure.config.EudiRQESUiConfig

interface ConfigLogic {

    /**
     * Build Type.
     */
    val appBuildType: AppBuildType get() = AppBuildType.getType()

    /**
     * Application Flavor.
     */
    val appFlavor: AppFlavor

    /**
     * Server Environment Configuration.
     */
    val environmentConfig: EnvironmentConfig

    /**
     * Application version.
     */
    val appVersion: String get() = BuildConfig.APP_VERSION

    /**
     * RQES Config.
     */
    val rqesConfig: EudiRQESUiConfig
}

enum class AppFlavor {
    DEV, DEMO
}

enum class AppBuildType {
    DEBUG, RELEASE;

    companion object {
        fun getType(): AppBuildType {
            return when (BuildConfig.BUILD_TYPE) {
                "debug" -> DEBUG
                else -> RELEASE
            }
        }
    }
}

abstract class EnvironmentConfig {
    val environment: ServerConfig
        get() {
            return when (AppBuildType.getType()) {
                AppBuildType.DEBUG -> ServerConfig.Debug
                AppBuildType.RELEASE -> ServerConfig.Release
            }
        }

    val connectTimeoutSeconds: Long get() = 60
    val readTimeoutSeconds: Long get() = 60

    /**
     * Proxy configuration loaded from BuildConfig.
     * Note: BuildConfig values from secrets plugin are Strings, so we need to parse them.
     */
    val proxyConfig: ProxyConfig
        get() = ProxyConfig(
            enabled = BuildConfig.PROXY_ENABLED.toBoolean(),
            host = BuildConfig.PROXY_HOST,
            port = BuildConfig.PROXY_PORT.toIntOrNull() ?: 0,
            username = BuildConfig.PROXY_USERNAME,
            password = BuildConfig.PROXY_PASSWORD
        )

    abstract fun getServerHost(): String
    sealed class ServerConfig {
        data object Debug : ServerConfig()
        data object Release : ServerConfig()
    }
}