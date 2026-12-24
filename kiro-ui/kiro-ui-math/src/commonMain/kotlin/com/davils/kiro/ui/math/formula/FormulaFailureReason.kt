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

package com.davils.kiro.ui.math.formula

/**
 * What can be wrong with the source of a formula.
 *
 * @since 1.0.0
 */
public enum class FormulaFailureReason {
    /**
     * The source has more characters than [com.davils.kiro.ui.math.Limits.TEXT].
     *
     * @since 1.0.0
     */
    TooLong,

    /**
     * The parts lie deeper in each other than [com.davils.kiro.ui.math.Limits.DEPTH], or a matrix has too many columns.
     *
     * @since 1.0.0
     */
    TooComplex,

    /**
     * Kiro does not know a command or an environment.
     *
     * @since 1.0.0
     */
    UnknownCommand,

    /**
     * Kiro has no shape for a character.
     *
     * @since 1.0.0
     */
    UnknownCharacter,

    /**
     * A part is missing, such as the argument of a command or the end of a group.
     *
     * @since 1.0.0
     */
    Incomplete,

    /**
     * Something stands where it means nothing, such as a brace that closes nothing.
     *
     * @since 1.0.0
     */
    Unexpected,
}
