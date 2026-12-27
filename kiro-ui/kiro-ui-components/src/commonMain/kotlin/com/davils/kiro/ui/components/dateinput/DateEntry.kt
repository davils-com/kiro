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

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.datetime.LocalDateTime

@Stable
internal class DateEntry(private var frame: DateFrame) {
    var parts: DateParts by mutableStateOf(DateParts())
        private set

    var focused: DateSegment? by mutableStateOf(null)
        private set

    private var typing: DigitEntry? = null
    private var settled: LocalDateTime? = null

    val value: LocalDateTime?
        get() = parts.value(frame.segments)?.takeIf(frame::accepts)

    private val isWritingYear: Boolean
        get() = focused == DateSegment.Year && !parts.hasWholeYear

    val isRefused: Boolean
        get() = parts.isFilled(frame.segments) && value == null && !isWritingYear

    val firstOpen: DateSegment?
        get() = frame.segments.firstOrNull { segment -> parts[segment] == null } ?: frame.segments.firstOrNull()

    fun bind(value: LocalDateTime?, frame: DateFrame) {
        val before = this.value
        this.frame = frame
        val after = this.value
        val isReframed = before != after && value != after
        if (value != settled || isReframed) parts = DateParts.of(value = value, segments = frame.segments)
        settled = value
    }

    fun focus(segment: DateSegment, isFocused: Boolean) {
        if (isFocused) {
            focused = segment
            typing = null
            return
        }
        if (focused == segment) focused = null
    }

    fun step(segment: DateSegment, count: Int) {
        typing = null
        change(parts.stepped(segment = segment, count = count, origin = frame.origin))
    }

    fun put(segment: DateSegment, number: Int) {
        typing = null
        change(parts.put(segment = segment, value = number.coerceIn(parts.rangeOf(segment))))
    }

    fun clear(segment: DateSegment): Boolean {
        typing = null
        val isFilled = parts[segment] != null
        change(parts.with(segment = segment, value = null))
        return isFilled
    }

    fun type(segment: DateSegment, digit: Int): Boolean {
        val started = typing ?: DigitEntry(buffer = "", range = parts.typingRangeOf(segment))
        val entry = started.typed(digit)
        typing = entry.takeUnless { typed -> typed.isDone }
        change(parts.with(segment = segment, value = entry.value))
        return entry.isDone
    }

    fun close(segment: DateSegment): Boolean {
        val isWritten = typing != null && parts[segment] != null
        if (isWritten) typing = null
        return isWritten
    }

    private fun change(next: DateParts) {
        val before = value
        parts = next
        val after = value
        val isEmptied = settled != null && !next.isFilled(frame.segments)
        if (after == before && !isEmptied) return
        settled = after
        frame.onValueChange(after)
    }

    override fun toString(): String = "DateEntry(isFocused=${focused != null})"
}
