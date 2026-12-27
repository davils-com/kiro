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

package com.davils.kiro.ui.code.text

import androidx.compose.ui.text.TextRange
import com.davils.kiro.ui.code.text.internal.TextCutter
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Divides a text into pieces that can be laid out one after the other, so that the time a text takes grows with its
 * length and no faster.
 *
 * A piece has at most 5,000 characters. It ends at the last line break it can hold, which belongs to no piece, else
 * after the last space, else between two letters. A text that is not longer is one piece.
 *
 * @param text the text.
 * @param whole the ranges that must not be divided, in the order of the text.
 * @return the pieces, in the order of the text.
 * @since 1.0.0
 */
@DavilsInternal
public fun textPiecesOf(text: CharSequence, whole: List<TextRange> = emptyList()): List<TextRange> =
    TextCutter(text = text, whole = whole).cut()
