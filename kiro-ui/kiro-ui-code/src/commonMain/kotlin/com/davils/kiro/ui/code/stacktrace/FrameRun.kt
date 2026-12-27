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

package com.davils.kiro.ui.code.stacktrace

internal class FrameRun(val start: Int, val frames: List<StackFrame>) {
    val isLibrary: Boolean get() = frames.first().isLibrary

    val key: String get() = start.toString()
}

internal fun runsOf(list: List<StackFrame>): List<FrameRun> {
    val frames = list.toList()
    val runs = mutableListOf<FrameRun>()
    var start = 0
    frames.forEachIndexed { index, frame ->
        val isLast = index == frames.lastIndex
        val isBreak = isLast || frames[index + 1].isLibrary != frame.isLibrary
        if (isBreak) {
            runs += FrameRun(start = start, frames = frames.subList(fromIndex = start, toIndex = index + 1))
            start = index + 1
        }
    }
    return runs
}
