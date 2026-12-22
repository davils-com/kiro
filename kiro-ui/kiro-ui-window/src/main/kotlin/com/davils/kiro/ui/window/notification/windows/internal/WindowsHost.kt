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

package com.davils.kiro.ui.window.notification.windows.internal

import com.davils.kiro.ui.window.notification.NotificationCapabilities
import com.davils.kiro.ui.window.notification.NotificationHost
import com.davils.kiro.ui.window.notification.NotificationPermission
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment

private const val GROUP: String = "kiro"

private const val ENABLED: Int = 0

private const val CANCELED_BY_USER: Int = 0

private const val TOKEN_SIZE: Long = 8

internal fun permissionOf(setting: Int?): NotificationPermission {
    val isDenied = setting != null && setting != ENABLED
    return NotificationPermission.Denied.takeIf { isDenied } ?: NotificationPermission.Granted
}

@DavilsPlatformBinding
internal class WindowsHost(
    private val applicationId: String,
    private val notifier: MemorySegment,
    private val cookie: MemorySegment,
    private val onSignal: (NotificationSignal) -> Unit,
    private val dispatcher: CoroutineDispatcher,
) : NotificationHost {
    private val shown: RecentToasts = RecentToasts()
    private val activated: ToastHandler = ToastHandler(ToastInterfaces.activatedHandler, ::onActivated)
    private val dismissed: ToastHandler = ToastHandler(ToastInterfaces.dismissedHandler, ::onDismissed)

    @Volatile
    private var isClosed: Boolean = false

    override val capabilities: NotificationCapabilities =
        NotificationCapabilities(hasButtons = true, isReplacing = true, isResponsive = true)

    override suspend fun permission(): NotificationPermission = withContext(dispatcher) {
        val setting = isolated { WindowsRuntime.number(notifier, ToastInterfaces.GET_SETTING) }
        permissionOf(setting.getOrNull())
    }

    override suspend fun requestPermission(): NotificationPermission = permission()

    override suspend fun show(spec: NotificationSpec): Boolean = withContext(dispatcher) {
        val sent = attempted { send(spec) }
        sent.isSuccess
    }

    override suspend fun withdraw(id: String) {
        val tag = toastTagOf(id)
        shown.remove(tag)
        withContext(dispatcher) { val _ = isolated { remove(tag) } }
    }

    override suspend fun close() {
        if (isClosed) return
        isClosed = true
        withContext(dispatcher) {
            val _ = isolated { WindowsRuntime.using(notifier) {} }
            WindowsRuntime.leave(cookie)
        }
    }

    override fun toString(): String = "WindowsHost"

    private fun send(spec: NotificationSpec) {
        val tag = toastTagOf(spec.id)
        WindowsRuntime.instance(ToastInterfaces.DOCUMENT) { instance ->
            WindowsRuntime.cast(instance, ToastInterfaces.documentText) { text ->
                WindowsRuntime.string(ToastXml.of(spec)) { xml ->
                    WindowsRuntime.call(text, ToastInterfaces.LOAD_XML, xml)
                }
            }
            WindowsRuntime.cast(instance, ToastInterfaces.document) { document ->
                WindowsRuntime.using(toastOf(document)) { toast -> present(toast = toast, tag = tag, spec = spec) }
            }
        }
    }

    private fun toastOf(document: MemorySegment): MemorySegment =
        WindowsRuntime.factory(ToastInterfaces.TOAST, ToastInterfaces.toastFactory) { factory ->
            WindowsRuntime.result(factory, ToastInterfaces.CREATE_TOAST, document)
        }

    private fun present(toast: MemorySegment, tag: String, spec: NotificationSpec) {
        WindowsRuntime.cast(toast, ToastInterfaces.taggedToast) { tagged ->
            WindowsRuntime.string(tag) { text -> WindowsRuntime.call(tagged, ToastInterfaces.PUT_TAG, text) }
            WindowsRuntime.string(GROUP) { text -> WindowsRuntime.call(tagged, ToastInterfaces.PUT_GROUP, text) }
        }
        Arena.ofConfined().use { arena ->
            val token = arena.allocate(TOKEN_SIZE, TOKEN_SIZE)
            WindowsRuntime.call(toast, ToastInterfaces.ADD_ACTIVATED, activated.instance, token)
            WindowsRuntime.call(toast, ToastInterfaces.ADD_DISMISSED, dismissed.instance, token)
        }
        shown[tag] = spec
        WindowsRuntime.call(notifier, ToastInterfaces.SHOW, toast)
    }

    private fun remove(tag: String) {
        WindowsRuntime.factory(ToastInterfaces.MANAGER, ToastInterfaces.managerStatics2) { manager ->
            WindowsRuntime.using(WindowsRuntime.result(manager, ToastInterfaces.GET_HISTORY)) { history ->
                WindowsRuntime.string(tag) { text ->
                    WindowsRuntime.string(GROUP) { group ->
                        WindowsRuntime.string(applicationId) { id ->
                            WindowsRuntime.call(history, ToastInterfaces.REMOVE_WITH_ID, text, group, id)
                        }
                    }
                }
            }
        }
    }

    private fun onActivated(toast: MemorySegment, arguments: MemorySegment) {
        val spec = shown[tagOf(toast)] ?: return
        val pressed = WindowsRuntime.cast(arguments, ToastInterfaces.activatedArguments) { found ->
            WindowsRuntime.text(found, ToastInterfaces.GET_ARGUMENTS)
        }
        val button = pressed.toIntOrNull()?.let(spec.buttons::getOrNull)
        val signal = button?.let { found -> NotificationSignal.Pressed(id = spec.id, button = found.id) }
        tell(signal ?: NotificationSignal.Activated(spec.id))
    }

    private fun onDismissed(toast: MemorySegment, arguments: MemorySegment) {
        val reason = WindowsRuntime.cast(arguments, ToastInterfaces.dismissedArguments) { found ->
            WindowsRuntime.number(found, ToastInterfaces.GET_REASON)
        }
        val spec = shown[tagOf(toast)]
        if (reason != CANCELED_BY_USER || spec == null) return
        shown.remove(toastTagOf(spec.id))
        tell(NotificationSignal.Closed(spec.id))
    }

    private fun tagOf(toast: MemorySegment): String = WindowsRuntime.cast(toast, ToastInterfaces.taggedToast) { found ->
        WindowsRuntime.text(found, ToastInterfaces.GET_TAG)
    }

    private fun tell(signal: NotificationSignal) {
        if (!isClosed) onSignal(signal)
    }
}
