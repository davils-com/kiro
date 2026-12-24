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

package com.davils.kiro.ui.diagram.mermaid.internal

import com.davils.kiro.ui.diagram.model.internal.LinkLine

internal enum class LinkFamily(val open: String, val char: Char, val line: LinkLine) {
    Dotted(open = "-.", char = '.', line = LinkLine.Dotted),
    Solid(open = "--", char = '-', line = LinkLine.Solid),
    Thick(open = "==", char = '=', line = LinkLine.Thick),
    Hidden(open = "~~~", char = '~', line = LinkLine.Hidden),
    ;

    companion object {
        fun at(cursor: Cursor, offset: Int = 0): LinkFamily? =
            entries.firstOrNull { family -> cursor.text.startsWith(family.open, startIndex = cursor.index + offset) }
    }
}
