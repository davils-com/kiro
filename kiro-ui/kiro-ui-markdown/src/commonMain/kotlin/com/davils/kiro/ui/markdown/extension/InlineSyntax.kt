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

/**
 * Reads parts of a text that Markdown does not know, such as a formula between two marks or a mention.
 *
 * It keeps no state of its own, because several documents may be read at once, and takes time in proportion to what it
 * reads. An exception means that nothing starts at the place.
 *
 * @since 1.0.0
 */
public interface InlineSyntax {
    /**
     * The characters that can start the part, such as `$` or `@`.
     *
     * @since 1.0.0
     */
    public val triggers: Set<Char>

    /**
     * Reads the part that starts at a character.
     *
     * @param text the whole text of the block.
     * @param start the index of the character, which is one of [triggers].
     * @return what was read, or `null` if no part starts here.
     * @since 1.0.0
     */
    public fun read(text: String, start: Int): InlineMatch?
}
