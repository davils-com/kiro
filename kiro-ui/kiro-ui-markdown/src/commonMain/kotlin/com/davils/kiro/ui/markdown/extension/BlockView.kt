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
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.view.MarkdownScope

/**
 * Draws blocks of a document in place of Kiro.
 *
 * @since 1.0.0
 */
public fun interface BlockView {
    /**
     * Decides whether this view draws a block. An exception means that it does not.
     *
     * @param block the block.
     * @return what draws the block, or `null` for a block this view does not know. An exception while it draws ends the
     *   composition, as everywhere in Compose, so read and check the block before you return it.
     * @since 1.0.0
     */
    public fun viewOf(block: MarkdownBlock): (@Composable MarkdownScope.() -> Unit)?
}
