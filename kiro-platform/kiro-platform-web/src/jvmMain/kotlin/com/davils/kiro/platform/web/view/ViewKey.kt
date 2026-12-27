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
 * A key, together with the keys that are held meanwhile.
 *
 * @property code the key, as the `VK_` numbers of `java.awt.event.KeyEvent` name it.
 * @param modifiers the keys that are held.
 * @since 1.0.0
 */
@DavilsInternal
public class ViewKey(public val code: Int, modifiers: Set<ViewModifier> = emptySet()) {
    /**
     * The keys that are held.
     *
     * @since 1.0.0
     */
    public val modifiers: Set<ViewModifier> = modifiers.immutableSet()

    override fun equals(other: Any?): Boolean = other is ViewKey && code == other.code && modifiers == other.modifiers

    override fun hashCode(): Int = listOf(code, modifiers).hashCode()

    override fun toString(): String = "ViewKey(code=$code, modifiers=$modifiers)"
}
