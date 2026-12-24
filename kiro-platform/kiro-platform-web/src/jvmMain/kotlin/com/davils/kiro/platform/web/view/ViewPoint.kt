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

package com.davils.kiro.platform.web.view

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableSet

/**
 * Where a pointer is on a page, and which keys are held meanwhile.
 *
 * @property left how many pixels it is away from the left edge.
 * @property top how many pixels it is away from the upper edge.
 * @param modifiers the keys that are held.
 * @since 1.0.0
 */
@DavilsInternal
public class ViewPoint(public val left: Double, public val top: Double, modifiers: Set<ViewModifier> = emptySet()) {
    /**
     * The keys that are held.
     *
     * @since 1.0.0
     */
    public val modifiers: Set<ViewModifier> = modifiers.immutableSet()

    override fun equals(other: Any?): Boolean = other is ViewPoint && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ViewPoint(left=$left, top=$top, modifiers=$modifiers)"

    private fun values(): List<Any?> = listOf(left, top, modifiers)
}
