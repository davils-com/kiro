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

package com.davils.kiro.ui.markdown.editor

/**
 * What a [MarkdownEditor] can do with the selected text. Each format takes itself back when the text has it already.
 *
 * @since 1.0.0
 */
public enum class MarkdownFormat {
    /**
     * Makes the lines a heading of the first level, then of the second, then of the third, then text again.
     *
     * @since 1.0.0
     */
    Heading,

    /**
     * Makes the text strong.
     *
     * @since 1.0.0
     */
    Bold,

    /**
     * Emphasizes the text.
     *
     * @since 1.0.0
     */
    Italic,

    /**
     * Strikes the text through.
     *
     * @since 1.0.0
     */
    Strikethrough,

    /**
     * Shows the text as code.
     *
     * @since 1.0.0
     */
    Code,

    /**
     * Makes the text a link and selects what is still missing.
     *
     * @since 1.0.0
     */
    Link,

    /**
     * Quotes the lines.
     *
     * @since 1.0.0
     */
    Quote,

    /**
     * Makes each line a point of a list.
     *
     * @since 1.0.0
     */
    BulletList,

    /**
     * Makes each line a numbered point of a list.
     *
     * @since 1.0.0
     */
    NumberedList,

    /**
     * Makes each line a task.
     *
     * @since 1.0.0
     */
    TaskList,

    /**
     * Makes the lines a block of code.
     *
     * @since 1.0.0
     */
    CodeBlock,
}
