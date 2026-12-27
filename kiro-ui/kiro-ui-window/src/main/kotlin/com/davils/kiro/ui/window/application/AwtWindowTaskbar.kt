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

package com.davils.kiro.ui.window.application

import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.awt.AWTEvent
import java.awt.Frame
import java.awt.Taskbar
import java.awt.Toolkit
import java.awt.Window
import java.awt.event.AWTEventListener
import java.awt.event.WindowEvent

private const val NO_PROGRESS: Int = -1

@DavilsPlatformBinding
internal object AwtWindowTaskbar : WindowTaskbar<Window> {
    private var opened: AWTEventListener? = null

    override val hasProgress: Boolean
        get() = NativeDockApi.taskbarFor(Taskbar.Feature.PROGRESS_VALUE_WINDOW) != null

    override val hasAttention: Boolean
        get() = NativeDockApi.taskbarFor(Taskbar.Feature.USER_ATTENTION_WINDOW) != null

    override fun windows(): List<Window> = Window.getWindows().filter { window -> window is Frame && window.isShowing }

    override fun onOpened(listener: ((Window) -> Unit)?) {
        val toolkit = Toolkit.getDefaultToolkit()
        opened?.let(toolkit::removeAWTEventListener)
        opened = listener?.let(::listenerOf)
        opened?.let { events -> toolkit.addAWTEventListener(events, AWTEvent.WINDOW_EVENT_MASK) }
    }

    override fun showProgress(window: Window, percent: Int?) {
        val taskbar = NativeDockApi.taskbarFor(Taskbar.Feature.PROGRESS_VALUE_WINDOW)
        taskbar?.setWindowProgressValue(window, percent ?: NO_PROGRESS)
    }

    override fun requestAttention(window: Window) {
        NativeDockApi.taskbarFor(Taskbar.Feature.USER_ATTENTION_WINDOW)?.requestWindowUserAttention(window)
    }

    private fun listenerOf(listener: (Window) -> Unit): AWTEventListener = AWTEventListener { event ->
        val window = (event as? WindowEvent)?.takeIf { happened -> happened.id == WindowEvent.WINDOW_OPENED }?.window
        (window as? Frame)?.let(listener)
    }
}
