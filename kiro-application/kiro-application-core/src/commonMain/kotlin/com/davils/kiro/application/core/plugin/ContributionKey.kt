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

package com.davils.kiro.application.core.plugin

import kotlin.reflect.KClass

/**
 * The key under which plugins contribute values of one type to the plugins that collect them, such as the menu entries
 * of a window or the routes of a navigation. It is made with [contributionKey].
 *
 * Two keys are the same only when they are the same object, so a key is declared once, as a top-level value.
 * Immutable and thread-safe.
 *
 * @param T the type of the contributions.
 * @property name the name of the key, shown in failures.
 * @param type the class of the contributions, against which every contribution read is checked.
 * @since 1.0.0
 */
public class ContributionKey<T : Any> internal constructor(public val name: String, internal val type: KClass<T>) {
    override fun toString(): String = "ContributionKey($name)"
}
