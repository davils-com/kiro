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

package com.davils.kiro.application.addon.instance.config.internal

import com.davils.kiro.application.addon.instance.Limits
import com.davils.kiro.application.addon.instance.ViolationCodes
import com.davils.kiro.application.addon.instance.internal.Bounds
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlinx.serialization.Serializable
import kotlin.reflect.KProperty

@Serializable
internal class LimitSettings(
    val frameBytes: Int = Limits.MAX_FRAME_BYTES,
    val arguments: Int = Limits.MAX_ARGUMENTS,
    val files: Int = Limits.MAX_FILES,
    val links: Int = Limits.MAX_LINKS,
    val forwardsPerSecond: Int = Limits.MAX_FORWARDS_PER_SECOND,
) : Validatable {
    private val facts: List<Int> get() = listOf(frameBytes, arguments, files, links, forwardsPerSecond)

    override fun ValidationScope.validate() {
        bounded(::frameBytes, frameBytes, Limits.MIN_FRAME_BYTES..Limits.MAX_FRAME_BYTES)
        bounded(::arguments, arguments, 0..Limits.MAX_ARGUMENTS)
        bounded(::files, files, 0..Limits.MAX_FILES)
        bounded(::links, links, 0..Limits.MAX_LINKS)
        bounded(::forwardsPerSecond, forwardsPerSecond, 1..Limits.MAX_FORWARDS_PER_SECOND)
    }

    fun toBounds(): Bounds = Bounds(
        frameBytes = frameBytes,
        arguments = arguments,
        files = files,
        links = links,
        forwardsPerSecond = forwardsPerSecond,
    )

    override fun equals(other: Any?): Boolean = other is LimitSettings && other.facts == facts

    override fun hashCode(): Int = facts.hashCode()

    override fun toString(): String =
        "LimitSettings(frameBytes=$frameBytes, arguments=$arguments, files=$files, links=$links, " +
            "forwardsPerSecond=$forwardsPerSecond)"

    private fun ValidationScope.bounded(property: KProperty<*>, value: Int, range: IntRange) {
        if (value in range) return
        fail(property, "must be from ${range.first} to ${range.last}", ViolationCodes.INVALID_LIMIT)
    }
}
