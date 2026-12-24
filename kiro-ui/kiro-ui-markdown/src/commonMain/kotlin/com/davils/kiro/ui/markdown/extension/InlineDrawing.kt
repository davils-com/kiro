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

package com.davils.kiro.ui.markdown.extension

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder

/**
 * How an [InlineView] draws a part of a text.
 *
 * @since 1.0.0
 */
@Immutable
public sealed interface InlineDrawing {
    /**
     * Draws the part as text that breaks and is selected with the text around it.
     *
     * @property text the text with its styles.
     * @since 1.0.0
     */
    public class Text(public val text: AnnotatedString) : InlineDrawing

    /**
     * Draws the part as a box in the line, such as a formula or a badge.
     *
     * @property placeholder how much room the box takes and how it is aligned.
     * @property description the text that is copied and read out in place of the box.
     * @property content draws the box.
     * @since 1.0.0
     */
    public class Box(
        public val placeholder: Placeholder,
        public val description: String,
        public val content: @Composable () -> Unit,
    ) : InlineDrawing
}
