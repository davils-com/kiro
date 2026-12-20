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

package com.davils.kiro.ui.core.testing

import androidx.compose.ui.geometry.Rect

/**
 * A place on the screen that breaks an [AccessibilityRule].
 *
 * @property rule the rule.
 * @property element the role, the name or the tag of the element, as far as it has one.
 * @property bounds where the element is, in pixels of its root.
 * @since 1.0.0
 */
public class AccessibilityFinding(
    public val rule: AccessibilityRule,
    public val element: String,
    public val bounds: Rect,
) {
    override fun equals(other: Any?): Boolean = other is AccessibilityFinding && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "$rule (WCAG ${rule.criterion}) at $element, $bounds"

    private fun values(): List<Any> = listOf(rule, element, bounds)
}
