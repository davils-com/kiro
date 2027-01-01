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

package com.davils.kiro.ui.terminal.view

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.terminal.screen.ScreenBadgeKind

/**
 * The colors of the signs beside the lines of a [TerminalView].
 *
 * @property open the color of a command that is waited for or runs.
 * @property success the color of a command that ended well.
 * @property failure the color of a command that failed.
 * @property bookmark the color of a line the user marked.
 * @since 1.0.0
 */
@Immutable
public class TerminalBadgeColors(
    public val open: Color,
    public val success: Color,
    public val failure: Color,
    public val bookmark: Color,
) {
    internal fun of(kind: ScreenBadgeKind): Color = when (kind) {
        ScreenBadgeKind.Open -> open
        ScreenBadgeKind.Success -> success
        ScreenBadgeKind.Failure -> failure
        ScreenBadgeKind.Bookmark -> bookmark
    }

    override fun equals(other: Any?): Boolean = other is TerminalBadgeColors && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String =
        "TerminalBadgeColors(open=$open, success=$success, failure=$failure, bookmark=$bookmark)"

    private fun values(): List<Color> = listOf(open, success, failure, bookmark)
}
