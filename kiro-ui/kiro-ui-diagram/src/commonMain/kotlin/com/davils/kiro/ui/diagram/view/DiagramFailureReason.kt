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

package com.davils.kiro.ui.diagram.view

/**
 * What is wrong with a diagram that was not read.
 *
 * @since 1.0.0
 */
public enum class DiagramFailureReason {
    /**
     * The first line names no kind of diagram that Kiro draws.
     *
     * @since 1.0.0
     */
    UnknownKind,

    /**
     * Something stands where it does not belong.
     *
     * @since 1.0.0
     */
    Unexpected,

    /**
     * Something is missing at the end, such as the end of a group or a bracket.
     *
     * @since 1.0.0
     */
    Incomplete,

    /**
     * The text has more characters than `Limits.TEXT`.
     *
     * @since 1.0.0
     */
    TooLong,

    /**
     * The diagram has more parts, or parts in parts, than `Limits` allows.
     *
     * @since 1.0.0
     */
    TooComplex,
}
