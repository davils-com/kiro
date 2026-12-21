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

import com.davils.katalog.files.FilePath
import com.davils.katalog.files.PathStyle
import com.davils.kiro.application.addon.autostart.Limits

private const val DRIVE: Char = ':'

internal object Launchers {
    fun isValid(text: String): Boolean {
        val isBounded = text.length in 1..Limits.MAX_LAUNCHER && isPrintable(text)
        return isBounded && (isPosix(text) || isWindows(text))
    }

    fun isPosix(text: String): Boolean = pathOf(text, PathStyle.Posix) != null

    fun isWindows(text: String): Boolean = text.getOrNull(1) == DRIVE && pathOf(text, PathStyle.Windows) != null

    fun isPrintable(text: String): Boolean = text.none { character -> character.isISOControl() }

    private fun pathOf(text: String, style: PathStyle): FilePath? {
        val parsed = FilePath.parseOrNull(text, style) ?: return null
        val isNormal = parsed.isAbsolute && parsed.nameCount > 0 && parsed.normalized() == parsed
        return parsed.takeIf { isNormal && "$parsed" == text }
    }
}
