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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.web.policy

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableMap

/**
 * What a web page may do. Without a rule it may do nothing but show what the application itself brings along.
 *
 * A certificate that is not valid is never accepted, no page reads files of the device, and no policy changes that. In
 * a browser and on Windows a person can still give a page a file, by choosing it in a field of the page.
 *
 * @property pages the origins whose pages can be opened, in the page as well as in its frames.
 * @property resources the origins from which a page loads pictures, scripts, styles, data and everything else.
 * @property bridge the origins whose pages can exchange messages with the application.
 * @property downloads the origins that can offer files, which the application gets as events.
 * @property profile where cookies and data are kept.
 * @property isScriptAllowed whether pages run scripts.
 * @property isInspectable whether the developer tools of the engine can be opened.
 * @since 1.0.0
 */
public class WebPolicy internal constructor(
    public val pages: OriginRules,
    public val resources: OriginRules,
    public val bridge: OriginRules,
    public val downloads: OriginRules,
    permissions: Map<WebPermission, OriginRules>,
    public val profile: WebProfile,
    public val isScriptAllowed: Boolean,
    public val isInspectable: Boolean,
) {
    /**
     * The origins that get a permission without asking. Every other origin is refused.
     *
     * @since 1.0.0
     */
    public val permissions: Map<WebPermission, OriginRules> = permissions.immutableMap()

    /**
     * Checks whether an origin has a permission.
     *
     * @param permission the permission.
     * @param origin the origin that asks.
     * @return whether it is granted.
     * @since 1.0.0
     */
    public fun grants(permission: WebPermission, origin: WebOrigin): Boolean =
        permissions[permission]?.covers(origin) == true

    override fun equals(other: Any?): Boolean = other is WebPolicy && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "WebPolicy(pages=$pages, resources=$resources, bridge=$bridge, " +
        "downloads=$downloads, permissions=$permissions, profile=$profile, isScriptAllowed=$isScriptAllowed, " +
        "isInspectable=$isInspectable)"

    private fun values(): List<Any?> =
        listOf(pages, resources, bridge, downloads, permissions, profile, isScriptAllowed, isInspectable)

    /**
     * Holds the default policy.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Allows only what the application brings along.
         *
         * @since 1.0.0
         */
        public val Default: WebPolicy = webPolicy { }
    }
}

/**
 * Describes what web pages may do.
 *
 * @param block names the origins and what they may do.
 * @return the policy.
 * @since 1.0.0
 */
public fun webPolicy(block: WebPolicyBuilder.() -> Unit): WebPolicy {
    val builder = WebPolicyBuilder().apply(block)
    return builder.build()
}
