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

package com.davils.kiro.ui.window.notification.macos.internal

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CompletableDeferred
import java.lang.foreign.MemoryLayout
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.atomic.AtomicReference

private const val DELEGATE: String = "KiroNotificationDelegate"

private const val METHOD_TYPES: String = "v@:@@@?"

private const val METHOD_PARAMETERS: Int = 5

private const val HANDLED: Int = 3

private const val COMPLETION: Int = 4

private const val DEFAULT_ACTION: String = "com.apple.UNNotificationDefaultActionIdentifier"

private const val DISMISS_ACTION: String = "com.apple.UNNotificationDismissActionIdentifier"

private const val SOUND_LIST_BANNER: Long = 2L or 8L or 16L

@DavilsPlatformBinding
internal object MacosCallbacks {
    private val listener: AtomicReference<((NotificationSignal) -> Unit)?> = AtomicReference(null)
    private val grant: AtomicReference<CompletableDeferred<Boolean>?> = AtomicReference(null)
    private val delivery: AtomicReference<CompletableDeferred<Boolean>?> = AtomicReference(null)
    private val status: AtomicReference<CompletableDeferred<Long>?> = AtomicReference(null)

    private val asked: MemorySegment by lazy {
        val parameters = listOf(ValueLayout.ADDRESS, ValueLayout.JAVA_BYTE, ValueLayout.ADDRESS)
        blockOf(parameters) { arguments -> grant.getAndSet(null)?.complete(arguments[1] != 0.toByte()) }
    }

    private val added: MemorySegment by lazy {
        blockOf(pointers(2)) { arguments ->
            val error = arguments[1] as? MemorySegment
            delivery.getAndSet(null)?.complete(error?.address() == 0L)
        }
    }

    private val settled: MemorySegment by lazy {
        blockOf(pointers(2)) { arguments ->
            val settings = arguments[1] as? MemorySegment
            val found = settings?.let { known -> ObjectiveC.number(known, "authorizationStatus") }
            found?.let { known -> status.getAndSet(null)?.complete(known) }
        }
    }

    private val delegate: MemorySegment by lazy {
        val methods = mapOf(
            "userNotificationCenter:willPresentNotification:withCompletionHandler:" to ::present,
            "userNotificationCenter:didReceiveNotificationResponse:withCompletionHandler:" to ::respond,
        )
        val implemented = methods.mapValues { [_, method] -> methodOf(method) }
        val type = ObjectiveC.subclass(name = DELEGATE, types = METHOD_TYPES, methods = implemented)
        ObjectiveC.ask(type, "new")
    }

    fun attach(center: MemorySegment, onSignal: (NotificationSignal) -> Unit) {
        listener.set(onSignal)
        builtOn(::detach) { ObjectiveC.tell(center, "setDelegate:", delegate) }
    }

    fun detach() {
        listener.set(null)
    }

    fun asking(call: (MemorySegment) -> Unit): CompletableDeferred<Boolean> = expecting(grant) { call(asked) }

    fun adding(call: (MemorySegment) -> Unit): CompletableDeferred<Boolean> = expecting(delivery) { call(added) }

    fun settings(call: (MemorySegment) -> Unit): CompletableDeferred<Long> = expecting(status) { call(settled) }

    private fun <T> expecting(
        slot: AtomicReference<CompletableDeferred<T>?>,
        call: () -> Unit,
    ): CompletableDeferred<T> {
        val expected = CompletableDeferred<T>()
        slot.set(expected)
        call()
        return expected
    }

    private fun pointers(count: Int): List<MemoryLayout> = List(count) { ValueLayout.ADDRESS }

    private fun blockOf(parameters: List<MemoryLayout>, action: (Array<Any?>) -> Unit): MemorySegment {
        val invoke = Foreign.callback(parameters) { arguments -> isolated { action(arguments) }.getOrNull() }
        return ObjectiveC.block(invoke)
    }

    private fun methodOf(action: (MemorySegment) -> Any): MemorySegment =
        Foreign.callback(pointers(METHOD_PARAMETERS)) { arguments ->
            val handled = arguments[HANDLED] as? MemorySegment
            val result = isolated { handled?.let(action) }
            val completion = arguments[COMPLETION] as? MemorySegment
            isolated { complete(completion, result.getOrNull() as? Long) }.getOrNull()
        }

    private fun complete(completion: MemorySegment?, options: Long?) {
        val block = completion ?: return
        if (options == null) return ObjectiveC.run(block)
        ObjectiveC.run(block, options)
    }

    private fun present(notification: MemorySegment): Any =
        SOUND_LIST_BANNER.takeIf { notification.address() != 0L } ?: 0L

    private fun respond(response: MemorySegment): Any {
        signalOf(response)?.let { signal -> listener.get()?.invoke(signal) }
        return Unit
    }

    private fun signalOf(response: MemorySegment): NotificationSignal? {
        val request = ObjectiveC.ask(ObjectiveC.ask(response, "notification"), "request")
        val id = ObjectiveC.text(ObjectiveC.ask(request, "identifier"))
        val action = ObjectiveC.text(ObjectiveC.ask(response, "actionIdentifier"))
        if (id == null || action == null) return null
        val known = mapOf(
            DEFAULT_ACTION to NotificationSignal.Activated(id),
            DISMISS_ACTION to NotificationSignal.Closed(id),
        )
        return known[action] ?: NotificationSignal.Pressed(id = id, button = action)
    }
}
