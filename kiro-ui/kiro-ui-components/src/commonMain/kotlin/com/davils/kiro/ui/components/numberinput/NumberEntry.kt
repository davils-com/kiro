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

package com.davils.kiro.ui.components.numberinput

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.primitive.textfield.BoundDraft

@Stable
internal class NumberEntry(private var frame: NumberFrame) {
    private val draft: BoundDraft<Double?> = BoundDraft()
    private var isSettled: Boolean by mutableStateOf(true)
    private var shown: Double? = null

    val text: String get() = draft.text ?: shown?.let(frame.style.format).orEmpty()

    private val isReadable: Boolean
        get() {
            val typed = draft.text ?: return true
            return typed.isBlank() || frame.style.parse(typed) != null
        }

    val isRefused: Boolean get() = isSettled && !isReadable

    private val number: Double?
        get() {
            val typed = draft.text ?: return shown
            return frame.style.parse(typed)
        }

    fun bind(value: Double?, frame: NumberFrame) {
        this.frame = frame
        shown = value
        draft.bind(value = value, isEnabled = frame.isEnabled)
    }

    fun type(text: String) {
        draft.type(text)
        isSettled = false
    }

    fun commit() {
        if (draft.text == null || isSettled) return
        val taken = number?.let(frame.scale::settled)
        isSettled = true
        if (isReadable) {
            draft.drop()
            shown = taken
        }
        report(taken)
    }

    fun step(count: Int) {
        if (!isReadable) {
            commit()
            return
        }
        val next = frame.scale.stepped(value = number, count = count)
        draft.drop()
        report(next)
    }

    fun canStep(count: Int): Boolean =
        frame.isEnabled && isReadable && frame.scale.canStep(value = number, count = count)

    private fun report(value: Double?) {
        draft.expect(value)
        frame.onValueChange(value)
    }

    override fun toString(): String = "NumberEntry(isRefused=$isRefused)"
}
