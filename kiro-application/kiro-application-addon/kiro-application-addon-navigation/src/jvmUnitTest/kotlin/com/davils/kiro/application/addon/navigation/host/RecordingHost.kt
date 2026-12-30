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

package com.davils.kiro.application.addon.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.LocalWindowExceptionHandlerFactory
import androidx.compose.ui.window.WindowExceptionHandlerFactory
import androidx.compose.ui.window.WindowState
import com.davils.kiro.application.addon.navigation.bench.NoFrame
import com.davils.kiro.ui.window.frame.WindowFrameApi
import com.davils.kiro.ui.window.host.WindowHost
import com.davils.kiro.ui.window.host.WindowSpec
import com.davils.kiro.ui.window.testing.WindowFrameMock
import com.davils.kore.core.annotation.DavilsInternal
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

@OptIn(ExperimentalComposeUiApi::class)
internal class RecordingHost : WindowHost {
    private val frames: MutableMap<WindowState, WindowFrameMock> = ConcurrentHashMap()
    private val infos: MutableMap<WindowState, FocusInfo> = ConcurrentHashMap()
    private val open: MutableMap<WindowState, WindowSpec> = ConcurrentHashMap()

    private val handlers: MutableMap<WindowState, WindowExceptionHandlerFactory> = ConcurrentHashMap()

    val visibilities: MutableList<Boolean> = CopyOnWriteArrayList()

    override val isDecorationSupported: Boolean get() = false

    val titles: List<String> get() = open.values.map { spec -> spec.title }.sorted()

    fun frameOf(state: WindowState): WindowFrameMock = frames.getOrPut(state) { WindowFrameMock() }

    fun infoOf(state: WindowState): FocusInfo = infos.getOrPut(state) { FocusInfo() }

    fun fail(state: WindowState, failure: Throwable) {
        val handler = checkNotNull(handlers[state]).exceptionHandler(unshownWindow())
        handler.onException(failure)
    }

    fun specOf(state: WindowState): WindowSpec = checkNotNull(open[state])

    fun stateTitled(title: String): WindowState = open.values.single { spec -> spec.title == title }.state

    @Composable
    override fun Open(spec: WindowSpec, content: @Composable FrameWindowScope.(WindowFrameApi) -> Unit) {
        val frame = remember(spec.state) { frameOf(spec.state) }
        val info = remember(spec.state) { infoOf(spec.state) }
        val isVisible = spec.options.isVisible
        val factory = LocalWindowExceptionHandlerFactory.current
        SideEffect {
            open[spec.state] = spec
            handlers[spec.state] = factory
        }
        LaunchedEffect(isVisible) { visibilities += isVisible }
        DisposableEffect(spec.state) { onDispose { val _ = open.remove(spec.state) } }
        CompositionLocalProvider(LocalWindowInfo provides info) { with(NoFrame) { content(frame) } }
    }
}
