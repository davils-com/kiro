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

package com.davils.kiro.application.addon.navigation.window.internal

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.stack.internal.RouterEnvironment
import com.davils.kiro.application.addon.navigation.stack.internal.TargetRouter
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.application.addon.navigation.window.WindowState
import com.davils.kore.core.identity.UuidV7
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

internal abstract class OpenWindow(geometry: WindowGeometry?) : WindowHandle {
    private val states: MutableStateFlow<WindowState> = MutableStateFlow(WindowState.Open)
    private val geometries: MutableStateFlow<WindowGeometry?> = MutableStateFlow(geometry)
    private val requests: MutableSharedFlow<Unit> =
        MutableSharedFlow(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    abstract val host: WindowHandleImpl
    abstract val owner: WindowId?
    open val part: Int? get() = null
    abstract val scope: CoroutineScope
    abstract val routing: RouterEnvironment
    abstract val front: TargetRouter
    abstract val isMain: Boolean
    abstract val isKept: Boolean
    abstract val questions: Int
    final override val id: WindowId = WindowId(UuidV7.random())
    final override val state: StateFlow<WindowState> = states.asStateFlow()
    final override val focusRequests: SharedFlow<Unit> = requests.asSharedFlow()
    final override val geometry: StateFlow<WindowGeometry?> = geometries.asStateFlow()
    final override val pages: PageRouter get() = front
    val isClosing: Boolean get() = states.value != WindowState.Open

    abstract suspend fun asked(reason: LeaveReason): NavigationResult?

    fun requestFocus() {
        val _ = requests.tryEmit(Unit)
    }

    open fun place(geometry: WindowGeometry) {
        geometries.value = geometry
    }

    fun beginClosing(): Boolean = states.compareAndSet(expect = WindowState.Open, update = WindowState.Closing)

    fun stayOpen() {
        val _ = states.compareAndSet(expect = WindowState.Closing, update = WindowState.Open)
    }

    open suspend fun dispose(reason: LeaveReason) {
        end()
    }

    fun end() {
        states.value = WindowState.Closed
    }

    override fun toString(): String = "WindowHandle(${kind.id}, $id, ${states.value})"
}
