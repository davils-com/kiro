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
 * What a part of a line of code is, which decides how a [HighlightStyle] draws it.
 *
 * @since 1.0.0
 */
public enum class TokenKind {
    /**
     * A comment.
     *
     * @since 1.0.0
     */
    Comment,

    /**
     * A string or a character.
     *
     * @since 1.0.0
     */
    Text,

    /**
     * A number.
     *
     * @since 1.0.0
     */
    Number,

    /**
     * A word the language reserves.
     *
     * @since 1.0.0
     */
    Keyword,

    /**
     * The name of a type.
     *
     * @since 1.0.0
     */
    Type,

    /**
     * The name of a function that is called or declared.
     *
     * @since 1.0.0
     */
    Function,

    /**
     * An annotation, a directive or a variable of a shell.
     *
     * @since 1.0.0
     */
    Annotation,

    /**
     * A key or an attribute.
     *
     * @since 1.0.0
     */
    Property,

    /**
     * The name of a tag in markup.
     *
     * @since 1.0.0
     */
    Tag,

    /**
     * The title of a section.
     *
     * @since 1.0.0
     */
    Heading,

    /**
     * A line that was added.
     *
     * @since 1.0.0
     */
    Added,

    /**
     * A line that was removed.
     *
     * @since 1.0.0
     */
    Removed,
}
