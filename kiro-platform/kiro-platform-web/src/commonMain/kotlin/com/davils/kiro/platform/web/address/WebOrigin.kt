/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.platform.web.address

import com.davils.kiro.platform.web.address.internal.HostNames
import com.davils.kiro.platform.web.address.internal.Ports

/**
 * Where a page comes from: the scheme, the host and the port of its address. Browsers keep origins apart, and so does
 * a policy.
 *
 * @property scheme the scheme in lower case, such as `https`.
 * @property host the host in lower case, such as `docs.example.com` or `[::1]`.
 * @property port the port, or `null` for the usual one of the scheme.
 * @since 1.0.0
 */
public class WebOrigin internal constructor(
    public val scheme: String,
    public val host: String,
    public val port: Int? = null,
) {
    /**
     * Whether nobody between the origin and this device can read or change what it sends: it speaks `https`, is this
     * device or is the application itself.
     *
     * @since 1.0.0
     */
    public val isSecure: Boolean get() = scheme != "http" || HostNames.isLocal(host)

    override fun equals(other: Any?): Boolean = other is WebOrigin && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    /**
     * Writes the origin the way a browser does.
     *
     * @return the origin, such as `https://docs.example.com`.
     * @since 1.0.0
     */
    override fun toString(): String = "$scheme://$host" + port?.let { number -> ":$number" }.orEmpty()

    private fun values(): List<Any?> = listOf(scheme, host, port)

    /**
     * Reads origins and names those of the application.
     *
     * @since 1.0.0
     */
    public companion object {
        internal const val SCHEME: String = "kiro"

        /**
         * The origin of the pages and files the application brings along.
         *
         * @since 1.0.0
         */
        public val Application: WebOrigin = WebOrigin(scheme = SCHEME, host = "app")

        /**
         * The origin of a text the application shows as a page. It is not that of the application, because the text can
         * come from anybody.
         *
         * @since 1.0.0
         */
        public val Text: WebOrigin = WebOrigin(scheme = SCHEME, host = "text")

        private val known: Set<String> = setOf("https", "http", SCHEME)

        private fun at(scheme: String, host: String, port: Int): WebOrigin {
            val named = port.takeIf { number -> number != Ports.usual(scheme) }
            return WebOrigin(scheme = scheme, host = host, port = named)
        }

        /**
         * Reads an origin.
         *
         * @param text the origin, such as `https://docs.example.com:8443`.
         * @return the origin, or `null` when it is none of a web page or the application.
         * @since 1.0.0
         */
        public fun parse(text: String): WebOrigin? {
            val scheme = text.substringBefore(delimiter = "://", missingDelimiterValue = "").lowercase()
            val place = text.substringAfter("://").lowercase()
            val host = HostNames.hostOf(place).takeIf { scheme in known } ?: return null
            val port = Ports.portOf(scheme = scheme, rest = place.drop(host.length))
            return port?.let { number -> at(scheme = scheme, host = host, port = number) }
        }
    }
}
