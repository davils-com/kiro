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

package com.davils.kiro.application.addon.config

import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.store.OnNewer
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Describes how a configuration is opened; every value has a default.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @param T the type of the model.
 * @since 1.0.0
 */
@DavilsDsl
public class ConfigDeclarationBuilder<T> internal constructor(
    private val definition: ConfigDefinition<T>,
    private val defaults: T?,
) : ValidatingBuilder<ConfigDeclaration<T>>() {
    override val subject: String get() = "configuration"

    /**
     * The prefix of the environment variables that override a value, such as `SERVER` for `SERVER_PORT`; `null`, the
     * default, for none. A policy wins over a variable.
     *
     * @since 1.0.0
     */
    public var environmentPrefix: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Whether the active profiles apply; `true` by default. It decides the place as well: a configuration with profiles
     * lies in a directory of its own once the application declares profiles, and so does the policy of an administrator
     * for it, such as `policy://server/server.yaml`.
     *
     * @since 1.0.0
     */
    public var isProfiled: Boolean = true
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Whether a change of a text shows while the application runs; `true` by default. A value that is marked with
     * `@RequiresRestart` waits for the next start either way.
     *
     * @since 1.0.0
     */
    public var isFollowed: Boolean = true
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * What happens when a text is not valid when the application starts; [OnInvalidText.Refuse] by default.
     *
     * @since 1.0.0
     */
    public var onInvalid: OnInvalidText = OnInvalidText.Refuse
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * What happens with a text that a newer version of the application wrote, such as after going back to an older one.
     *
     * With `null`, the default, it is read as far as this version knows it and never written to where a text that is
     * not valid does not keep the application from starting either, that is with [OnInvalidText.Defaults], and refused
     * otherwise. With [OnNewer.Fail] it counts as a text that is not valid, so [onInvalid] decides.
     *
     * @since 1.0.0
     */
    public var onNewer: OnNewer? = null
        set(value) {
            checkOpen()
            field = value
        }

    private val formerIds: MutableList<String> = mutableListOf()

    /**
     * Names ids this configuration had in earlier versions of the application, so that a new name loses nothing. The
     * text of the user moves to the new place at the next start, unless there is one already. What an administrator
     * wrote under a former id keeps counting below that under the new one, and the health is degraded until it is
     * moved.
     *
     * @param ids the former ids, the oldest first.
     * @since 1.0.0
     */
    public fun formerly(vararg ids: String) {
        checkOpen()
        formerIds += ids
    }

    override fun assemble(): ConfigDeclaration<T> = ConfigDeclaration(
        definition = definition,
        defaults = defaults,
        environmentPrefix = environmentPrefix,
        isProfiled = isProfiled,
        isFollowed = isFollowed,
        onInvalid = onInvalid,
        onNewer = onNewer ?: OnNewer.ReadOnly.takeIf { onInvalid == OnInvalidText.Defaults } ?: OnNewer.Fail,
        formerIds = formerIds.toList(),
    )
}
