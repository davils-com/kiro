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

package com.davils.kiro.ui.markdown

/**
 * How much a Markdown document may hold, so that a document from outside costs a bounded amount of time and memory.
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * The most characters of a document.
     *
     * @since 1.0.0
     */
    public const val TEXT: Int = 2_000_000

    /**
     * How deep quotes, lists and the styles of a text may be nested; what lies deeper is shown as text.
     *
     * @since 1.0.0
     */
    public const val DEPTH: Int = 32

    /**
     * The most columns of a table; a table with more is shown as text.
     *
     * @since 1.0.0
     */
    public const val COLUMNS: Int = 100

    /**
     * The most cells of a table, missing ones included; the rows after them are shown as text.
     *
     * @since 1.0.0
     */
    public const val CELLS: Int = 10_000

    /**
     * The most cells of all tables of a document together, missing ones included. The table that reaches them ends
     * there, and what follows of it and every later table is shown as text.
     *
     * @since 1.0.0
     */
    public const val DOCUMENT_CELLS: Int = 20_000

    /**
     * About how many blocks one list, quote or footnote holds with everything in it, items included. What follows goes
     * on as a block of its own, so that [LazyMarkdown][com.davils.kiro.ui.markdown.view.LazyMarkdown] never lays out
     * more of them at once.
     *
     * @since 1.0.0
     */
    public const val BLOCKS: Int = 5_000
}
