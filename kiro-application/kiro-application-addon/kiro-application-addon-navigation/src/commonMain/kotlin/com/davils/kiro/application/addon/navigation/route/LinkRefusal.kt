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

package com.davils.kiro.application.addon.navigation.route

/**
 * Why a link was refused. It names the rule, never the text of the link.
 *
 * @since 1.0.0
 */
public enum class LinkRefusal {
    /**
     * The link is longer than [com.davils.kiro.application.addon.navigation.Limits.MAX_PATH_LENGTH] characters, before
     * or after it was written in its canonical form.
     *
     * @since 1.0.0
     */
    TooLong,

    /**
     * The path does not start with `/`.
     *
     * @since 1.0.0
     */
    NotAbsolute,

    /**
     * The path has more than [com.davils.kiro.application.addon.navigation.Limits.MAX_PATH_SEGMENTS] segments.
     *
     * @since 1.0.0
     */
    TooManySegments,

    /**
     * A segment of the path is empty, as in `//` or a trailing `/`.
     *
     * @since 1.0.0
     */
    EmptySegment,

    /**
     * A segment of the path is `.` or `..`, written as it is or percent-encoded.
     *
     * @since 1.0.0
     */
    DotSegment,

    /**
     * A character that a link must percent-encode stands as it is, such as a space, a letter beyond ASCII, or a `+`,
     * `=` or `&` inside a part of the query.
     *
     * @since 1.0.0
     */
    InvalidCharacter,

    /**
     * A `%` is not followed by two hexadecimal digits.
     *
     * @since 1.0.0
     */
    InvalidEscape,

    /**
     * The percent-encoded bytes are no well-formed UTF-8, or a value starts with a byte order mark, which a link
     * could not be read back with.
     *
     * @since 1.0.0
     */
    InvalidEncoding,

    /**
     * A decoded value holds a control character, such as `%00`.
     *
     * @since 1.0.0
     */
    ControlCharacter,

    /**
     * A decoded segment of the path holds a `/` or a `\`, such as `%2F`.
     *
     * @since 1.0.0
     */
    EncodedSeparator,

    /**
     * A decoded value is longer than [com.davils.kiro.application.addon.navigation.Limits.MAX_PARAMETER_LENGTH]
     * characters.
     *
     * @since 1.0.0
     */
    ParameterTooLong,

    /**
     * The query has more than [com.davils.kiro.application.addon.navigation.Limits.MAX_QUERY_PARAMETERS] parameters.
     *
     * @since 1.0.0
     */
    TooManyQueryParameters,

    /**
     * The query is empty, or a part of it is no `name=value` with a name in lower case.
     *
     * @since 1.0.0
     */
    InvalidQuery,

    /**
     * A parameter appears twice in the query.
     *
     * @since 1.0.0
     */
    DuplicateQueryParameter,

    /**
     * The link has a fragment, which the navigation never reads.
     *
     * @since 1.0.0
     */
    Fragment,

    /**
     * The system opened a link whose scheme the addon Instance does not allow.
     *
     * @since 1.0.0
     */
    DisallowedScheme,
}
