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

import com.davils.kiro.application.core.internal.plugin.Installation
import com.davils.kiro.application.core.plugin.Plugin
import com.davils.knot.shutdown.Shutdown
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import com.davils.kore.core.identity.UuidV7
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.violation.ViolationPath

/**
 * Describes an application for [kiro]: its identity, its telemetry, its timeouts and the plugins it is assembled from.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class ApplicationBuilder internal constructor(private val instance: UuidV7) :
    ValidatingBuilder<ApplicationConfiguration>() {
    private var identity: ApplicationIdentity? = null
    private var isIdentityDeclared: Boolean = false
    private var telemetry: Telemetry? = null
    private var timeouts: Timeouts? = null
    private val plugins: MutableList<Installation<*, *>> = mutableListOf()

    override val subject: String get() = "application"

    /**
     * The coordinated shutdown the application registers its tasks with; `null`, the default, for one of its own.
     *
     * @since 1.0.0
     */
    public var shutdown: Shutdown? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Declares the identity of the application; required.
     *
     * @param block the identity.
     * @since 1.0.0
     */
    public fun identity(block: ApplicationIdentityBuilder.() -> Unit) {
        isIdentityDeclared = true
        identity = nested(ApplicationIdentityBuilder(instance), ::identity, block)
    }

    /**
     * Declares the telemetry of the application; every value has a default.
     *
     * @param block the telemetry.
     * @since 1.0.0
     */
    public fun telemetry(block: TelemetryBuilder.() -> Unit) {
        telemetry = nested(TelemetryBuilder(), ::telemetry, block)
    }

    /**
     * Declares how long the plugins may take to start; every value has a default.
     *
     * @param block the timeouts.
     * @since 1.0.0
     */
    public fun timeouts(block: TimeoutsBuilder.() -> Unit) {
        timeouts = nested(TimeoutsBuilder(), ::timeouts, block)
    }

    /**
     * Installs [plugin] with the configuration [configure] sets, which is validated at once; its problems are
     * reported under `plugins/<name>`.
     *
     * @param B the builder of the configuration.
     * @param C the validated configuration.
     * @param I the instance the plugin provides.
     * @param plugin the plugin.
     * @param configure sets the configuration of the plugin.
     * @since 1.0.0
     */
    public fun <B : ValidatingBuilder<C>, C : Validatable, I : Any> install(
        plugin: Plugin<B, C, I>,
        configure: B.() -> Unit = {},
    ) {
        checkOpen()
        val builder = plugin.configuration()
        builder.configure()
        val report = builder.validate()
        adopt(report.violations, ViolationPath.named(::plugins).key(plugin.name))
        if (!report.isValid) return
        plugins += Installation(plugin, builder.build())
    }

    override fun assemble(): ApplicationConfiguration = ApplicationConfiguration(
        identity = identity,
        isIdentityDeclared = isIdentityDeclared,
        telemetry = telemetry ?: TelemetryBuilder().build(),
        timeouts = timeouts ?: TimeoutsBuilder().build(),
        shutdown = shutdown,
        installations = plugins.toList(),
    )
}
