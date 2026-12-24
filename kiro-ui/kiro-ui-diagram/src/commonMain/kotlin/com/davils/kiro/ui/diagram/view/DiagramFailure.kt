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
 * Why a diagram was not read.
 *
 * @property reason what is wrong.
 * @property position the index in the source of the statement or sign where it was noticed.
 * @since 1.0.0
 */
public class DiagramFailure(public val reason: DiagramFailureReason, public val position: Int) {
    override fun equals(other: Any?): Boolean =
        other is DiagramFailure && reason == other.reason && position == other.position

    override fun hashCode(): Int = listOf(reason, position).hashCode()

    override fun toString(): String = "DiagramFailure(reason=$reason, position=$position)"
}
