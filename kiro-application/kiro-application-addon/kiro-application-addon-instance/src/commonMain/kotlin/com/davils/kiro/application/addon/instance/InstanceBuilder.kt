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

package com.davils.kiro.application.addon.instance

import com.davils.kiro.application.addon.instance.internal.InstancePlatform
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import kotlin.time.Duration

/**
 * Describes the addon [Instance] in `install(Instance) { … }`.
 *
 * Not thread-safe; it is used by one thread while the application is described and cannot be changed after it was
 * built.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class InstanceBuilder internal constructor() : ValidatingBuilder<InstanceConfiguration>() {
    private val schemes: MutableList<String> = mutableListOf()
    private var arguments: InstanceArguments = InstanceArguments(
        declaredFlags = emptyList(),
        declaredOptions = emptyList(),
    )

    override val subject: String get() = "instance"

    /**
     * Whether the application runs once per user, host and installation, the default, or as often as it is started.
     * The policy of an administrator may say otherwise.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var mode: InstanceMode = InstanceMode.Single
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * What the running instance does with its windows when a later start hands over; [Handoff.Show] by default.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var handoff: Handoff = Handoff.Show
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How long a later start tries to reach the running instance before its start fails, from
     * [Limits.MIN_HANDOFF_TIMEOUT] to [Limits.MAX_HANDOFF_TIMEOUT]; [Limits.DEFAULT_HANDOFF_TIMEOUT] by default.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var handoffTimeout: Duration = Limits.DEFAULT_HANDOFF_TIMEOUT
        set(value) {
            checkOpen()
            field = value
        }

    internal var platform: InstancePlatform? = null

    /**
     * Allows links of [names], such as `myapp` for `myapp://servers/3`, in lower case. A later start hands over only
     * links of these schemes, and the policy of an administrator may allow fewer.
     *
     * @param names the schemes.
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public fun schemes(vararg names: String) {
        checkOpen()
        schemes += names
    }

    /**
     * Declares the flags and options of the application. An argument it does not declare is left out of the own start
     * and refuses a handoff.
     *
     * @param block the declarations.
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public fun arguments(block: ArgumentsBuilder.() -> Unit) {
        arguments = nested(ArgumentsBuilder(), InstanceConfiguration::arguments, block) ?: return
    }

    override fun assemble(): InstanceConfiguration = InstanceConfiguration(
        mode = mode,
        schemes = schemes.toSet(),
        arguments = arguments,
        handoff = handoff,
        handoffTimeout = handoffTimeout,
        platform = platform,
    )
}
