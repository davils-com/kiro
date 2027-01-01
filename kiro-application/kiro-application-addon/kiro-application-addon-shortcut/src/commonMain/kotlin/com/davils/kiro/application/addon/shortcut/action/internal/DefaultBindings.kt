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

package com.davils.kiro.application.addon.shortcut.action.internal

import com.davils.kiro.application.addon.shortcut.Limits
import com.davils.kiro.application.addon.shortcut.ViolationCodes
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kore.core.validation.ValidationScope

internal class DefaultBindings(
    private val common: List<KeySequence>,
    private val apple: List<KeySequence>?,
    private val browser: List<KeySequence>?,
) {
    fun of(platform: KeyPlatform): List<KeySequence> {
        val inBrowser = browser.takeIf { platform.isBrowser }
        val onApple = apple.takeIf { platform.isApple }
        return inBrowser ?: onApple ?: common
    }

    fun ValidationScope.validate(isGlobal: Boolean, isPreemptive: Boolean) {
        val places = listOf(common, apple.orEmpty(), browser.orEmpty())
        val hasTooMany = places.any { bindings -> bindings.size > Limits.MAX_BINDINGS }
        if (hasTooMany) fail("must have at most ${Limits.MAX_BINDINGS} bindings", ViolationCodes.TOO_MANY)
        val problems = places.flatten().mapNotNull { binding ->
            BindingProblem.of(sequence = binding, isGlobal = isGlobal, isPreemptive = isPreemptive)
        }
        problems.distinct().forEach { problem -> fail(problem.reason, ViolationCodes.INVALID_BINDING) }
    }

    override fun equals(other: Any?): Boolean = other is DefaultBindings && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DefaultBindings(common=${common.size})"

    private fun values(): List<List<KeySequence>?> = listOf(common, apple, browser)
}
