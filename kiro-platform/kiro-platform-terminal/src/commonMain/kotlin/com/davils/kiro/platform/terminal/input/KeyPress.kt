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

package com.davils.kiro.platform.terminal.input

/**
 * What a person did with a key.
 *
 * @property key the key, or `null` for one that writes a character.
 * @property text what the key writes, empty for none. Control and alt change nothing here.
 * @property code the character of the key without any other key, such as `a` for `A`, or 0 when nobody knows.
 * @property modifiers the keys held with it.
 * @property kind whether it went down, is held or went up.
 * @constructor Describes the key.
 * @since 1.0.0
 */
public class KeyPress(
    public val key: TerminalKey? = null,
    public val text: String = "",
    public val code: Int = 0,
    public val modifiers: KeyModifiers = KeyModifiers.None,
    public val kind: KeyKind = KeyKind.Press,
) {
    /**
     * Shows what kind of key it is, never what it writes.
     *
     * @return the key as text.
     * @since 1.0.0
     */
    override fun toString(): String = "KeyPress(isText=${key == null}, kind=$kind)"
}
