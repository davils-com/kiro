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

package com.davils.kiro.ui.code.codeeditor

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.TextLayoutResult
import kotlin.math.roundToInt

/**
 * The part of a text that a [CodeEditor] shows, to follow it, to bring a place into view and to give the editor the
 * focus. Use one viewport for one editor.
 *
 * @since 1.0.0
 */
@Stable
public class CodeEditorViewport {
    internal val scroll: ScrollState = ScrollState(initial = 0)

    internal val focus: FocusRequester = FocusRequester()

    internal var layout: TextLayoutResult? by mutableStateOf(null)

    internal var inset: Int by mutableIntStateOf(0)

    /**
     * The index of the first character of the first line that is shown, `0` before the editor is there.
     *
     * @since 1.0.0
     */
    public val firstVisible: Int
        get() = layout?.run { getLineStart(getLineForVerticalPosition((scroll.value - inset).toFloat())) } ?: 0

    /**
     * Whether the text is longer than the editor.
     *
     * @since 1.0.0
     */
    public val isScrollable: Boolean get() = layout != null && scroll.maxValue > 0

    /**
     * Whether the end of the text is shown.
     *
     * @since 1.0.0
     */
    public val isAtEnd: Boolean get() = scroll.value >= scroll.maxValue || layout == null

    /**
     * Scrolls the line of a character to the top, as far as the text allows.
     *
     * @param offset the index of the character; one beyond the text means its end.
     * @since 1.0.0
     */
    public suspend fun scrollTo(offset: Int) {
        val shown = layout ?: return
        val line = shown.getLineForOffset(offset.coerceIn(0..shown.layoutInput.text.length))
        val _ = scroll.scrollTo(shown.getLineTop(line).roundToInt() + inset)
    }

    /**
     * Gives the text the focus. Does nothing while no editor uses this viewport.
     *
     * @since 1.0.0
     */
    public fun requestFocus() {
        if (layout != null) focus.requestFocus()
    }
}

/**
 * Remembers the viewport of a [CodeEditor].
 *
 * @return the viewport, at the start of the text.
 * @since 1.0.0
 */
@Composable
public fun rememberCodeEditorViewport(): CodeEditorViewport = remember { CodeEditorViewport() }
