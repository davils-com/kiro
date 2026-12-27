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

package com.davils.kiro.ui.core.focus

import androidx.compose.ui.input.key.Key
import com.davils.kore.core.annotation.DavilsInternal

/**
 * A key together with the keys that are held meanwhile, as [HostKeys] name it.
 *
 * @property key the key itself.
 * @property isControlHeld whether Control is held.
 * @property isAltHeld whether Alt or Option is held.
 * @property isShiftHeld whether Shift is held.
 * @property isMetaHeld whether Command or the Windows key is held.
 * @since 1.0.0
 */
@DavilsInternal
public class HostKey(
    public val key: Key,
    public val isControlHeld: Boolean = false,
    public val isAltHeld: Boolean = false,
    public val isShiftHeld: Boolean = false,
    public val isMetaHeld: Boolean = false,
) {
    /**
     * Returns whether [other] is the same key with the same keys held.
     *
     * @param other the value to compare with.
     * @return whether both are equal.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is HostKey && values() == other.values()

    /**
     * Returns a hash code that matches [equals].
     *
     * @return the hash code.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Returns the key and what is held, for logs and debuggers.
     *
     * @return a readable text.
     * @since 1.0.0
     */
    override fun toString(): String = "HostKey(key=$key, held=${held()})"

    private fun held(): List<String> = listOfNotNull(
        "Control".takeIf { isControlHeld },
        "Alt".takeIf { isAltHeld },
        "Shift".takeIf { isShiftHeld },
        "Meta".takeIf { isMetaHeld },
    )

    private fun values(): List<Any> = listOf(key, isControlHeld, isAltHeld, isShiftHeld, isMetaHeld)
}
