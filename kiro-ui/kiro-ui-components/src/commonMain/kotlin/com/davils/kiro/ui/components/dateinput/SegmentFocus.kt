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

package com.davils.kiro.ui.components.dateinput

import androidx.compose.ui.focus.FocusRequester

internal class SegmentFocus(layout: DateLayout, isReversed: Boolean) {
    private val segments: List<DateSegment> = layout.segments

    private val shown: List<DateSegment> = shownOf(layout.runs.asReversed().takeIf { isReversed } ?: layout.runs)

    private val requesters: Map<DateSegment, FocusRequester> = segments.associateWith { FocusRequester() }

    fun requester(segment: DateSegment): FocusRequester = requesters.getValue(segment)

    fun request(segment: DateSegment?): Boolean = requesters[segment]?.requestFocus() == true

    fun move(from: DateSegment, count: Int): Boolean = request(segments.getOrNull(segments.indexOf(from) + count))

    fun moveRight(from: DateSegment, count: Int): Boolean = request(shown.getOrNull(shown.indexOf(from) + count))

    private fun shownOf(runs: List<List<DatePiece>>): List<DateSegment> =
        runs.flatten().mapNotNull { piece -> (piece as? DatePiece.Field)?.segment }
}
