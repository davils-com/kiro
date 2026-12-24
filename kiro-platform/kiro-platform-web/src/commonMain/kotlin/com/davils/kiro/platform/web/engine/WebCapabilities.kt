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

package com.davils.kiro.platform.web.engine

/**
 * What the web engine here can do.
 *
 * @property isAvailable whether pages can be opened at all.
 * @property engine the name of the engine, such as `WebKit`, or an empty text without one.
 * @property hasResources whether a page of the application reaches the other files of the application.
 * @property hasScripting whether the application can run scripts in a page.
 * @property hasHistory whether the application can go back and forward and sees where the page is.
 * @property hasFind whether a text can be found.
 * @property hasPrint whether a page can be printed.
 * @property isLayered whether other parts of the user interface can lie on top of a page.
 * @since 1.0.0
 */
public class WebCapabilities(
    public val isAvailable: Boolean = false,
    public val engine: String = "",
    public val hasResources: Boolean = isAvailable,
    public val hasScripting: Boolean = isAvailable,
    public val hasHistory: Boolean = isAvailable,
    public val hasFind: Boolean = isAvailable,
    public val hasPrint: Boolean = isAvailable,
    public val isLayered: Boolean = isAvailable,
) {
    override fun equals(other: Any?): Boolean = other is WebCapabilities && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "WebCapabilities(isAvailable=$isAvailable, engine=$engine, " +
        "hasResources=$hasResources, hasScripting=$hasScripting, hasHistory=$hasHistory, hasFind=$hasFind, " +
        "hasPrint=$hasPrint, isLayered=$isLayered)"

    private fun values(): List<Any?> =
        listOf(isAvailable, engine, hasResources, hasScripting, hasHistory, hasFind, hasPrint, isLayered)
}
