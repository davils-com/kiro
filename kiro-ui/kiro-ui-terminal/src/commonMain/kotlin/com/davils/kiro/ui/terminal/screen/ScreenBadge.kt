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

package com.davils.kiro.ui.terminal.screen

import androidx.compose.runtime.Immutable

/**
 * A sign at the left of a line, which shows where a command begins and how it ended.
 *
 * @property row the line on the screen, from 0.
 * @property kind what the badge says.
 * @since 1.0.0
 */
@Immutable
public class ScreenBadge(public val row: Int, public val kind: ScreenBadgeKind) {
    override fun equals(other: Any?): Boolean = other is ScreenBadge && row == other.row && kind == other.kind

    override fun hashCode(): Int = listOf(row, kind).hashCode()

    override fun toString(): String = "ScreenBadge(row=$row, kind=$kind)"
}
