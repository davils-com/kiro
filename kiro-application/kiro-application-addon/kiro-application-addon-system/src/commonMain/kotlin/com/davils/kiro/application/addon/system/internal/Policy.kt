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

package com.davils.kiro.application.addon.system.internal

import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.SystemEventKind
import kotlin.time.Duration

private const val NONE: String = "none"

internal class Policy(
    val inhibitions: Set<Inhibition>? = null,
    val maxInhibition: Duration? = null,
    val detectorInterval: Duration? = null,
    val detectorTolerance: Duration? = null,
    val events: Map<SystemEventKind, Boolean> = emptyMap(),
) {
    private val facts: List<Any?>
        get() = listOf(inhibitions, maxInhibition, detectorInterval, detectorTolerance, events)

    override fun equals(other: Any?): Boolean = other is Policy && other.facts == facts

    override fun hashCode(): Int = facts.hashCode()

    override fun toString(): String =
        "Policy(inhibitions=${inhibitions ?: NONE}, maxInhibition=${maxInhibition ?: NONE}, events=${events.size})"

    companion object {
        val None: Policy = Policy()
    }
}
