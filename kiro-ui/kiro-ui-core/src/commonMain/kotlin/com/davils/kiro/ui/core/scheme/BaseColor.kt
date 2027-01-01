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

package com.davils.kiro.ui.core.scheme

import com.davils.kiro.ui.core.color.ColorRole

/**
 * One of the few colors a [ColorScheme] is made of. Every other role of the theme follows from them.
 *
 * @property key the name of the color in a file, such as `onAccent`.
 * @property role the role that shows the color as it is.
 * @since 1.0.0
 */
public enum class BaseColor(public val key: String, public val role: ColorRole) {
    /**
     * The color of the floor of a window.
     *
     * @since 1.0.0
     */
    Background(key = "background", role = ColorRole.SurfaceCanvas),

    /**
     * The color of cards, menus and dialogs.
     *
     * @since 1.0.0
     */
    Surface(key = "surface", role = ColorRole.SurfaceRaised),

    /**
     * The color of areas set into the floor.
     *
     * @since 1.0.0
     */
    Sunken(key = "sunken", role = ColorRole.SurfaceSunken),

    /**
     * The color of text.
     *
     * @since 1.0.0
     */
    Text(key = "text", role = ColorRole.ContentStrong),

    /**
     * The color of secondary text.
     *
     * @since 1.0.0
     */
    Subtle(key = "subtle", role = ColorRole.ContentSubtle),

    /**
     * The color of borders and separators.
     *
     * @since 1.0.0
     */
    Border(key = "border", role = ColorRole.StrokeDefault),

    /**
     * The color of the most important action and of everything that is selected.
     *
     * @since 1.0.0
     */
    Accent(key = "accent", role = ColorRole.AccentSolid),

    /**
     * The color of text on the accent.
     *
     * @since 1.0.0
     */
    OnAccent(key = "onAccent", role = ColorRole.AccentOnSolid),

    /**
     * The color of information.
     *
     * @since 1.0.0
     */
    Info(key = "info", role = ColorRole.InfoSolid),

    /**
     * The color of success.
     *
     * @since 1.0.0
     */
    Success(key = "success", role = ColorRole.SuccessSolid),

    /**
     * The color of a warning.
     *
     * @since 1.0.0
     */
    Warning(key = "warning", role = ColorRole.WarningSolid),

    /**
     * The color of an error and of a destructive action.
     *
     * @since 1.0.0
     */
    Critical(key = "critical", role = ColorRole.CriticalSolid),
    ;

    /**
     * Finds a base color by its name in a file.
     *
     * @since 1.0.0
     */
    public companion object {
        private val keys: Map<String, BaseColor> = entries.associateBy(BaseColor::key)

        /**
         * Returns the base color of a name.
         *
         * @param key the name of the color, such as `onAccent`.
         * @return the base color, or `null` when none has this name.
         * @since 1.0.0
         */
        public fun of(key: String): BaseColor? = keys[key]
    }
}
