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

package com.davils.kiro.ui.diagram.mermaid.internal

import com.davils.kiro.ui.diagram.view.DiagramFailure
import com.davils.kiro.ui.diagram.view.DiagramFailureReason

internal class Problem {
    var failure: DiagramFailure? = null
        private set

    val isNone: Boolean get() = failure == null

    fun report(reason: DiagramFailureReason, position: Int): Nothing? {
        failure = failure ?: DiagramFailure(reason = reason, position = position)
        return null
    }

    fun unexpected(position: Int): Nothing? = report(reason = DiagramFailureReason.Unexpected, position = position)

    fun incomplete(position: Int): Nothing? = report(reason = DiagramFailureReason.Incomplete, position = position)

    fun tooComplex(position: Int): Nothing? = report(reason = DiagramFailureReason.TooComplex, position = position)
}
