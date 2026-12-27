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

package com.davils.kiro.ui.diagram

/**
 * The limits of diagrams. What is beyond them is shown as its source.
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * The most characters of a diagram.
     *
     * @since 1.0.0
     */
    public const val TEXT: Int = 50_000

    /**
     * The most nodes, states, groups, participants or slices of a diagram.
     *
     * @since 1.0.0
     */
    public const val NODES: Int = 200

    /**
     * The most links, or messages and notes of a sequence.
     *
     * @since 1.0.0
     */
    public const val LINKS: Int = 400

    /**
     * The most groups or frames that lie in each other.
     *
     * @since 1.0.0
     */
    public const val DEPTH: Int = 8

    /**
     * The most steps that an arrow of a flowchart is long; one that is written longer is drawn this long.
     *
     * @since 1.0.0
     */
    public const val SPAN: Int = 10

    /**
     * The most points at which the links of a flowchart pass a level between their ends, in all groups together.
     *
     * @since 1.0.0
     */
    public const val POINTS: Int = 20_000
}
