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
 * What a person did with the mouse over a terminal.
 *
 * @property kind what happened.
 * @property button the button, or `null` for a move without one.
 * @property column the cell below the pointer, from 0.
 * @property row the line below the pointer, from 0.
 * @property x the place in pixels from the left.
 * @property y the place in pixels from the top.
 * @property modifiers the keys held with it.
 * @constructor Describes the action.
 * @since 1.0.0
 */
public class MouseAction(
    public val kind: MouseKind,
    public val button: MouseButton?,
    public val column: Int,
    public val row: Int,
    public val x: Int = 0,
    public val y: Int = 0,
    public val modifiers: KeyModifiers = KeyModifiers.None,
) {
    /**
     * Shows what happened and where.
     *
     * @return the action as text.
     * @since 1.0.0
     */
    override fun toString(): String = "MouseAction($kind, button=${button ?: ""}, column=$column, row=$row)"
}
