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
 * Reads blocks that Markdown does not know, such as a formula between two marks.
 *
 * It is asked for every line that could start a block. It keeps no state of its own, because several documents may be
 * read at once; what an open block needs lives in the [BlockReader]. An exception means that the line starts no block.
 *
 * @since 1.0.0
 */
public fun interface BlockSyntax {
    /**
     * Decides whether a line starts a block.
     *
     * @param line the line without its indentation and its line break.
     * @return what reads the block, or `null` if the line does not start one.
     * @since 1.0.0
     */
    public fun open(line: String): BlockReader?
}
