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

package com.davils.kiro.application.addon.desktop.splash

import com.davils.kaddon.core.StartFailure
import com.davils.kiro.application.addon.desktop.Limits
import com.davils.kiro.application.addon.desktop.ViolationCodes
import com.davils.kiro.application.addon.desktop.internal.SplashLook
import com.davils.kiro.application.addon.desktop.internal.SplashTimes
import com.davils.kiro.application.addon.desktop.internal.Step
import com.davils.kiro.application.addon.desktop.internal.line
import com.davils.kiro.application.addon.navigation.ui.StartLook
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.window.splash.SplashScaling
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlin.reflect.KProperty
import kotlin.time.Duration

/**
 * The validated description of a splash screen, as [SplashBuilder] describes it.
 *
 * Immutable.
 *
 * @property name the name of the application, or `null` for that of its identity.
 * @property version the version, or `null` for that of the identity of the application.
 * @property subtitle a line that describes the application, or `null` for none.
 * @property edition the edition, or `null` for none.
 * @property vendor the name of the vendor, or `null` for none.
 * @property copyright the copyright notice, or `null` for none.
 * @param times how long the splash screen shows at least and goes on once the addons run.
 * @param steps the named steps.
 * @param failure returns the text of a failed start.
 * @param look the icon, the style and the content of the window, and how it behaves.
 * @since 1.0.0
 */
public class SplashConfiguration internal constructor(
    public val name: String?,
    public val version: String?,
    public val subtitle: Message?,
    public val edition: String?,
    public val vendor: String?,
    public val copyright: String?,
    times: SplashTimes,
    internal val steps: List<Step>,
    internal val failure: (StartFailure) -> Message,
    internal val look: SplashLook,
) : Validatable {
    /**
     * How long the splash screen shows at least.
     *
     * @since 1.0.0
     */
    public val minimumDuration: Duration = times.minimum

    /**
     * How long the splash screen goes on once the addons run, before the windows are built behind it.
     *
     * @since 1.0.0
     */
    public val settleDuration: Duration = times.settle

    /**
     * Whether the splash screen stays above the windows of every application.
     *
     * @since 1.0.0
     */
    public val isAlwaysOnTop: Boolean = look.behavior.isAlwaysOnTop

    /**
     * Whether the splash screen grows with the texts and the interface.
     *
     * @since 1.0.0
     */
    public val scaling: SplashScaling = look.behavior.scaling

    /**
     * How the splash screen takes the appearance of the application.
     *
     * @since 1.0.0
     */
    public val startLook: StartLook = look.behavior.look

    override fun ValidationScope.validate() {
        line(::name, name)
        line(::version, version)
        line(::subtitle, subtitle?.literal)
        line(::edition, edition)
        line(::vendor, vendor)
        line(::copyright, copyright)
        duration(::minimumDuration, minimumDuration)
        duration(::settleDuration, settleDuration)
        validateSteps()
    }

    /**
     * Shows the number of steps and the shortest time.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String = "SplashConfiguration(steps=${steps.size}, minimumDuration=$minimumDuration)"

    private fun ValidationScope.duration(property: KProperty<*>, value: Duration) {
        val isAllowed = value in Duration.ZERO..Limits.MAX_MINIMUM_DURATION
        if (isAllowed) return
        fail(
            property,
            "must not be negative or longer than ${Limits.MAX_MINIMUM_DURATION}",
            ViolationCodes.INVALID_DURATION,
        )
    }

    private fun ValidationScope.validateSteps() {
        each(::steps, steps) { step -> line(step::label, step.label.literal) }
        if (steps.size > Limits.MAX_STEPS) {
            fail(::steps, "must hold at most ${Limits.MAX_STEPS}", ViolationCodes.TOO_MANY_STEPS)
        }
        val addons = steps.map { step -> step.addon }
        val isUnique = addons.size == addons.toSet().size
        if (!isUnique) fail(::steps, "must name every addon once", ViolationCodes.DUPLICATE_STEP)
    }
}
