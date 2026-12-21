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

package com.davils.kiro.ui.components.prose

/**
 * The scope in which a paragraph, a list item or a block quote of a [Prose] declares its text piece by piece, in the
 * order of the calls.
 *
 * @since 1.0.0
 */
public interface ProseTextScope {
    /**
     * Adds running text.
     *
     * @param text the text.
     * @since 1.0.0
     */
    public fun text(text: String)

    /**
     * Adds text that stands out, in the strong weight of the style.
     *
     * @param text the text.
     * @since 1.0.0
     */
    public fun strong(text: String)

    /**
     * Adds text that is stressed, in italics.
     *
     * @param text the text.
     * @since 1.0.0
     */
    public fun emphasis(text: String)

    /**
     * Adds code in the line, in the code family and on the code color of the style.
     *
     * @param text the code.
     * @since 1.0.0
     */
    public fun code(text: String)

    /**
     * Adds a link: an underlined text that is a control of its own, with the role of a button and named by its text,
     * which the Tab key reaches and Enter and Space activate.
     *
     * @param text the text of the link.
     * @param onClick called when the link is activated.
     * @since 1.0.0
     */
    public fun link(text: String, onClick: () -> Unit)
}
