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

package com.davils.kiro.platform.terminal.cursor

/**
 * The cursors a program shows besides the main one. They stay where they are on the screen when it scrolls, so a frame
 * of the history has none.
 *
 * @property cursors where they are and how they look.
 * @property paint their color.
 * @property textPaint the color of the text under them. It means nothing when [paint] comes from the cell.
 * @since 1.0.0
 */
public class ExtraCursors internal constructor(
    public val cursors: List<TerminalCursor>,
    public val paint: CursorPaint,
    public val textPaint: CursorPaint,
) {
    /**
     * Shows how many there are.
     *
     * @return the cursors as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ExtraCursors(cursors=${cursors.size}, paint=$paint, textPaint=$textPaint)"
}
