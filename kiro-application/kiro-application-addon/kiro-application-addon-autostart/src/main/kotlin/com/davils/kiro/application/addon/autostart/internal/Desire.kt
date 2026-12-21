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

package com.davils.kiro.application.addon.autostart.internal

private const val NONE: String = "none"

internal class Desire(val isPolicyOn: Boolean?, val isLocked: Boolean, val isWished: Boolean?) {
    private val facts: List<Any?> get() = listOf(isPolicyOn, isLocked, isWished)

    fun resolved(isDefault: Boolean): Boolean = isPolicyOn ?: isWished ?: isDefault

    override fun equals(other: Any?): Boolean = other is Desire && other.facts == facts

    override fun hashCode(): Int = facts.hashCode()

    override fun toString(): String =
        "Desire(isPolicyOn=${isPolicyOn ?: NONE}, isLocked=$isLocked, isWished=${isWished ?: NONE})"
}
