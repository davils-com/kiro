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

package com.davils.kiro.platform.web.policy

import com.davils.kore.core.annotation.DavilsDsl

/**
 * Describes a [WebPolicy] for [webPolicy].
 *
 * @since 1.0.0
 */
@DavilsDsl
public class WebPolicyBuilder internal constructor() {
    private val pages = OriginRulesBuilder()
    private val resources = OriginRulesBuilder()
    private val bridge = OriginRulesBuilder()
    private val downloads = OriginRulesBuilder()
    private val permissions = mutableMapOf<WebPermission, OriginRulesBuilder>()

    /**
     * Where cookies and data are kept, in memory unless this says otherwise.
     *
     * @since 1.0.0
     */
    public var profile: WebProfile = WebProfile.Temporary

    /**
     * Whether pages run scripts.
     *
     * @since 1.0.0
     */
    public var isScriptAllowed: Boolean = true

    /**
     * Whether the developer tools of the engine can be opened. They show everything a page knows, so they stay closed
     * in a release.
     *
     * @since 1.0.0
     */
    public var isInspectable: Boolean = false

    /**
     * Names the origins whose pages can be opened.
     *
     * @param block names them.
     * @since 1.0.0
     */
    public fun pages(block: OriginRulesBuilder.() -> Unit) {
        pages.block()
    }

    /**
     * Names the origins from which a page loads pictures, scripts, styles and data. Without them these are the origins
     * of [pages].
     *
     * @param block names them.
     * @since 1.0.0
     */
    public fun resources(block: OriginRulesBuilder.() -> Unit) {
        resources.block()
    }

    /**
     * Names the origins whose pages can exchange messages with the application, besides the pages it brings along.
     * They get to use what the application offers there, so name only those you run yourself. Describing the policy
     * fails when this allows every secure origin.
     *
     * @param block names them.
     * @since 1.0.0
     */
    public fun bridge(block: OriginRulesBuilder.() -> Unit) {
        bridge.block()
    }

    /**
     * Names the origins that can offer files.
     *
     * @param block names them.
     * @since 1.0.0
     */
    public fun downloads(block: OriginRulesBuilder.() -> Unit) {
        downloads.block()
    }

    /**
     * Names the origins that get a permission. The operating system can still ask the person.
     *
     * @param permission the permission.
     * @param block names them.
     * @since 1.0.0
     */
    public fun permit(permission: WebPermission, block: OriginRulesBuilder.() -> Unit) {
        permissions.getOrPut(permission, ::OriginRulesBuilder).block()
    }

    internal fun build(): WebPolicy {
        val listeners = bridge.build()
        require(!listeners.isAnySecure) { "The bridge needs the names of the origins that use it" }
        val named = resources.takeUnless(OriginRulesBuilder::isEmpty) ?: pages
        return WebPolicy(
            pages = pages.build(),
            resources = named.build(),
            bridge = listeners,
            downloads = downloads.build(),
            permissions = permissions.mapValues { [_, rules] -> rules.build() },
            profile = profile,
            isScriptAllowed = isScriptAllowed,
            isInspectable = isInspectable,
        )
    }
}
