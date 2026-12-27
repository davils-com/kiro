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

internal class WindowDock<W : Any>(private val taskbar: WindowTaskbar<W>) {
    fun setProgress(percent: Int?) {
        if (!taskbar.hasProgress) return
        val show = { window: W -> taskbar.showProgress(window = window, percent = percent) }
        taskbar.onOpened(show.takeIf { percent != null })
        taskbar.windows().forEach(show)
    }

    fun requestAttention() {
        if (!taskbar.hasAttention) return
        val windows = taskbar.windows()
        windows.firstOrNull()?.let(taskbar::requestAttention)
    }

    override fun toString(): String = "WindowDock"
}
