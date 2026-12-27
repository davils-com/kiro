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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.web.drive.internal.macos

import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.web.drive.internal.BridgeCall
import com.davils.kiro.platform.web.drive.internal.DriverEvent
import com.davils.kiro.platform.web.drive.internal.DriverHost
import com.davils.kiro.platform.web.policy.WebPermission
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment

@DavilsPlatformBinding
internal class WebKitContent(private val host: DriverHost, private val tasks: WebKitTasks) {
    fun onDialog(dialog: WebKitDialog) {
        val event = DriverEvent.Asked(
            kind = dialog.kind,
            origin = WebKit.originOf(dialog.frame),
            text = ObjectiveC.text(dialog.text).orEmpty(),
            suggestion = ObjectiveC.text(dialog.suggestion).orEmpty(),
        ) { answer -> MainThread.insist { dialog.answer(answer) } }
        host.onEvent(event)
    }

    fun decideCapture(origin: MemorySegment, frame: MemorySegment, type: Long): Long =
        decide(origin = origin, frame = frame, wanted = captures[type].orEmpty())

    fun decidePlace(origin: MemorySegment, frame: MemorySegment): Long =
        decide(origin = origin, frame = frame, wanted = listOf(WebPermission.Location))

    private fun decide(origin: MemorySegment, frame: MemorySegment, wanted: List<WebPermission>): Long {
        val asking = listOf(WebKit.originIn(origin), WebKit.originOf(frame))
        val isAgreed = wanted.all { permission ->
            asking.all { place -> host.grants(permission = permission, origin = place) }
        }
        return GRANTED.takeIf { isAgreed && wanted.isNotEmpty() } ?: REFUSED
    }

    fun onMessage(message: MemorySegment) {
        val frame = ObjectiveC.ask(message, "frameInfo")
        val origin = WebKit.originOf(frame)
        if (!ObjectiveC.flag(frame, "isMainFrame") || !host.hears(origin)) return
        val text = ObjectiveC.text(string = ObjectiveC.ask(message, "body"), limit = BridgeCall.LONGEST + 1)
        text?.let { written -> host.onEvent(DriverEvent.Called(origin = origin, text = written)) }
    }

    fun onTask(task: MemorySegment) {
        tasks.start(task)
    }

    fun onTaskStopped(task: MemorySegment) {
        tasks.stop(task)
    }

    companion object {
        const val REFUSED: Long = 2
        const val SCREEN_REFUSED: Long = 0

        private const val GRANTED: Long = 1

        private val captures: Map<Long, List<WebPermission>> = mapOf(
            0L to listOf(WebPermission.Camera),
            1L to listOf(WebPermission.Microphone),
            2L to listOf(WebPermission.Camera, WebPermission.Microphone),
        )
    }
}
