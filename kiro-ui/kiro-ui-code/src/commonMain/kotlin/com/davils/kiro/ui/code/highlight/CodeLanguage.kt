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

package com.davils.kiro.ui.code.highlight

/**
 * A language whose code can be highlighted.
 *
 * Most languages are described with [codeLanguage]. One whose lines need more than that implements this interface. An
 * implementation is called with whatever a person typed or a document holds: it never throws, takes time in proportion
 * to the line and keeps no state of its own, so that several blocks can use it at once.
 *
 * @since 1.0.0
 */
public interface CodeLanguage {
    /**
     * The name of the language in lower case, such as `kotlin`.
     *
     * @since 1.0.0
     */
    public val name: String

    /**
     * Other names of the language in lower case, such as the ending of its files.
     *
     * @since 1.0.0
     */
    public val aliases: Set<String>

    /**
     * Finds the parts of one line.
     *
     * @param line the line, without its line break.
     * @param state what the line before left open.
     * @return the parts of the line and what it leaves open.
     * @since 1.0.0
     */
    public fun tokenize(line: String, state: LineState): TokenizedLine
}
