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

import com.davils.kiro.platform.foreign.windows.WindowsToastListener
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kore.core.annotation.DavilsInternal
import java.util.concurrent.atomic.AtomicLong

internal class ToastReactions(private val onSignal: (NotificationSignal) -> Unit) : WindowsToastListener {
    private val shown: RecentToasts = RecentToasts()

    private val numbers: AtomicLong = AtomicLong()

    @Volatile
    private var isClosed: Boolean = false

    fun expect(spec: NotificationSpec): ExpectedToast {
        val tag = toastTagOf(spec.id)
        val toast = ExpectedToast(tag = tag, number = numbers.incrementAndGet(), spec = spec)
        shown[tag] = toast
        return toast
    }

    fun forget(id: String): String {
        val tag = toastTagOf(id)
        shown.remove(tag)
        return tag
    }

    fun close() {
        isClosed = true
    }

    override fun activated(tag: String, arguments: String) {
        val toast = shown[tag] ?: return
        val number = arguments.substringBefore(ToastXml.BETWEEN).toLongOrNull()
        val isReplaced = number != null && number != toast.number
        if (!isReplaced) choose(spec = toast.spec, place = arguments.substringAfter(ToastXml.BETWEEN, ""))
    }

    private fun choose(spec: NotificationSpec, place: String) {
        val button = place.toIntOrNull()?.let(spec.buttons::getOrNull)
        val signal = button?.let { found -> NotificationSignal.Pressed(id = spec.id, button = found.id) }
        tell(signal ?: NotificationSignal.Activated(spec.id))
    }

    override fun dismissed(tag: String, reason: Int) {
        if (reason == CLOSED_BY_PERSON) leave(tag)
    }

    override fun failed(tag: String, code: Int) {
        leave(tag)
    }

    private fun leave(tag: String) {
        val spec = shown[tag]?.spec ?: return
        shown.remove(tag)
        tell(NotificationSignal.Closed(spec.id))
    }

    private fun tell(signal: NotificationSignal) {
        if (!isClosed) onSignal(signal)
    }

    private companion object {
        const val CLOSED_BY_PERSON: Int = 0
    }
}
