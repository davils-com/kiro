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

package com.davils.kiro.application.addon.navigation.config

import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kiro.application.addon.navigation.appearance.ContrastMode
import com.davils.kiro.application.addon.navigation.appearance.MotionMode
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.konfig.core.policy.OnUnknown
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The configuration `appearance` of konfig, version 1: the [AppearanceSettings] in `appearance.yaml`.
 *
 * @since 1.0.0
 */
public val appearanceConfiguration: ConfigDefinition<AppearanceSettings> = configuration("appearance") {
    policies { onUnknown = OnUnknown.Fail }
    validation { settings ->
        if (settings.textScale !in Appearance.TEXT_SCALES) {
            fail(settings::textScale, "must lie within ${Appearance.TEXT_SCALES}")
        }
        if (settings.interfaceScale !in Appearance.INTERFACE_SCALES) {
            fail(settings::interfaceScale, "must lie within ${Appearance.INTERFACE_SCALES}")
        }
    }
}

/**
 * The appearance of an application as a text holds it.
 *
 * @property mode `system`, `light` or `dark`.
 * @property textScale the size of the texts as a multiple of the size the system asks for.
 * @property interfaceScale the size of everything, the texts among it, as a multiple of its normal size.
 * @property contrast `system`, `standard` or `high`.
 * @property motion `system`, `reduced` or `full`.
 * @since 1.0.0
 */
@Serializable
public class AppearanceSettings(
    public val mode: Mode = Mode.System,
    public val textScale: Float = 1f,
    public val interfaceScale: Float = 1f,
    public val contrast: Contrast = Contrast.System,
    public val motion: Motion = Motion.System,
) {
    override fun equals(other: Any?): Boolean = other is AppearanceSettings && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AppearanceSettings(" +
        "mode=$mode, " +
        "textScale=$textScale, " +
        "interfaceScale=$interfaceScale, " +
        "contrast=$contrast, " +
        "motion=$motion)"

    internal fun appearance(): Appearance = Appearance(
        mode = mode.color,
        textScale = textScale,
        interfaceScale = interfaceScale,
        contrast = contrast.mode,
        motion = motion.mode,
    )

    private fun values(): List<Any> = listOf(mode, textScale, interfaceScale, contrast, motion)

    /**
     * The colour mode as a text holds it.
     *
     * @property color the mode of the navigation.
     * @since 1.0.0
     */
    @Serializable
    public enum class Mode(public val color: ColorMode) {
        /**
         * Follows the appearance of the system.
         *
         * @since 1.0.0
         */
        @SerialName("system")
        System(ColorMode.System),

        /**
         * Always light.
         *
         * @since 1.0.0
         */
        @SerialName("light")
        Light(ColorMode.Light),

        /**
         * Always dark.
         *
         * @since 1.0.0
         */
        @SerialName("dark")
        Dark(ColorMode.Dark),
    }

    /**
     * The contrast as a text holds it.
     *
     * @property mode the mode of the navigation.
     * @since 1.0.0
     */
    @Serializable
    public enum class Contrast(public val mode: ContrastMode) {
        /**
         * Follows the system.
         *
         * @since 1.0.0
         */
        @SerialName("system")
        System(ContrastMode.System),

        /**
         * Always the contrast of the theme.
         *
         * @since 1.0.0
         */
        @SerialName("standard")
        Standard(ContrastMode.Standard),

        /**
         * Always a strong contrast.
         *
         * @since 1.0.0
         */
        @SerialName("high")
        High(ContrastMode.High),
    }

    /**
     * The motion as a text holds it.
     *
     * @property mode the mode of the navigation.
     * @since 1.0.0
     */
    @Serializable
    public enum class Motion(public val mode: MotionMode) {
        /**
         * Follows the system.
         *
         * @since 1.0.0
         */
        @SerialName("system")
        System(MotionMode.System),

        /**
         * Always without movement.
         *
         * @since 1.0.0
         */
        @SerialName("reduced")
        Reduced(MotionMode.Reduced),

        /**
         * Always as the theme says.
         *
         * @since 1.0.0
         */
        @SerialName("full")
        Full(MotionMode.Full),
    }

    internal companion object {
        fun of(appearance: Appearance): AppearanceSettings = AppearanceSettings(
            mode = Mode.entries.first { mode -> mode.color == appearance.mode },
            textScale = appearance.textScale,
            interfaceScale = appearance.interfaceScale,
            contrast = Contrast.entries.first { contrast -> contrast.mode == appearance.contrast },
            motion = Motion.entries.first { motion -> motion.mode == appearance.motion },
        )
    }
}
