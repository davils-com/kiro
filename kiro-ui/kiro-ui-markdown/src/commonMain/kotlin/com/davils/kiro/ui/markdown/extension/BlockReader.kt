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

import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.SourceRange

/**
 * Reads one block of a [BlockSyntax], line by line. An exception leaves the block as text.
 *
 * @since 1.0.0
 */
public interface BlockReader {
    /**
     * Takes the next line after the one that started the block.
     *
     * @param line the line without its line break.
     * @return whether the line belongs to the block and whether the block goes on.
     * @since 1.0.0
     */
    public fun read(line: String): BlockProgress

    /**
     * Ends the block, also when the document ended before it.
     *
     * @param source the lines of the block as they were read, the first one included.
     * @param range where the block stands in the source of the document.
     * @return the block.
     * @since 1.0.0
     */
    public fun close(source: String, range: SourceRange): MarkdownBlock
}
