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

package com.davils.kiro.application.core

import com.davils.kiro.application.core.internal.plugin.Assembled
import com.davils.kiro.application.core.internal.plugin.Assembly
import com.davils.kiro.application.core.internal.plugin.Installation
import com.davils.kiro.application.core.internal.plugin.Problem
import com.davils.knot.shutdown.Shutdown
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

/**
 * The validated description of an application, as [ApplicationBuilder] assembles it: the identity, the telemetry,
 * the timeouts, the shutdown and the plugins in the order they start.
 *
 * Immutable and thread-safe.
 *
 * @property telemetry the telemetry of the application.
 * @property timeouts the timeouts of the start of the plugins.
 * @property shutdown the shutdown the application registers with, or null for one of its own.
 * @since 1.0.0
 */
public class ApplicationConfiguration internal constructor(
    private val identity: ApplicationIdentity?,
    private val isIdentityDeclared: Boolean,
    public val telemetry: Telemetry,
    public val timeouts: Timeouts,
    public val shutdown: Shutdown?,
    installations: List<Installation<*, *>>,
) : Validatable {
    private val count: Int = installations.size

    internal val assembly: Assembly? = identity?.takeIf { count <= Limits.MAX_PLUGINS }?.let { found ->
        Assembly(installations, found)
    }

    internal val order: List<Assembled<*, *>> = assembly?.order.orEmpty()

    private val plugins: Map<String, List<Problem>> = assembly?.problems.orEmpty()

    /**
     * The identity of the application.
     *
     * @since 1.0.0
     */
    public val applicationIdentity: ApplicationIdentity
        get() = checkNotNull(identity) { "Only a valid configuration is handed out" }

    /**
     * The names of the plugins, in the order they start.
     *
     * @since 1.0.0
     */
    public val pluginNames: List<String>
        get() = order.map { assembled -> assembled.name }

    override fun ValidationScope.validate() {
        if (!isIdentityDeclared) fail(::identity, "is required", ViolationCodes.MISSING_IDENTITY)
        if (count > Limits.MAX_PLUGINS) {
            fail(::plugins, "must be at most ${Limits.MAX_PLUGINS}, but are $count", ViolationCodes.TOO_MANY_PLUGINS)
        }
        each(::plugins, plugins) { problems -> problems.forEach { problem -> fail(problem.message, problem.code) } }
    }

    override fun toString(): String {
        val shown: Any = identity ?: MISSING
        return "ApplicationConfiguration(identity=$shown, plugins=$pluginNames)"
    }

    private companion object {
        private const val MISSING: String = "missing"
    }
}
