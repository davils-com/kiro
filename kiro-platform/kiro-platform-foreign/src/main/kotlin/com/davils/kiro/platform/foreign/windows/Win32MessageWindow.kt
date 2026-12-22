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

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.time.Duration

private const val CLASS_SIZE: Int = 80

private const val CLASS_PROCEDURE: Long = 8

private const val CLASS_INSTANCE: Long = 24

private const val CLASS_NAME: Long = 64

private const val MESSAGE_SIZE: Long = 48

private const val MESSAGE_PARENT: Long = -3

private const val ATOM_MASK: Int = 0xFFFF

private const val QUIT: Int = 0x0012

private const val RUN: Int = 0x8100

private const val TOOL_WINDOW: Int = 0x0000_0080

private const val NO_ACTIVATE: Int = 0x0800_0000

private const val POPUP: Int = Int.MIN_VALUE

private const val MAX_ACTIONS: Int = 64

@DavilsInternal
@DavilsPlatformBinding
internal class Win32MessageWindow private constructor(
    private val name: String,
    private val scope: WindowScope,
    private val handler: MessageHandler,
    private val timeout: Duration,
) : MessageWindow {
    private val className: String = "Kiro.MessageWindow.${counter.incrementAndGet()}"
    private val started: CompletableFuture<MemorySegment> = CompletableFuture()
    private val actions: LinkedBlockingQueue<FutureTask<*>> = LinkedBlockingQueue(MAX_ACTIONS)
    private val closing: AtomicBoolean = AtomicBoolean(false)
    private val thread: Thread = Thread(::loop, "kiro-message-window").apply { isDaemon = true }

    @Volatile
    private var threadId: Int = 0

    @Volatile
    private var window: MemorySegment = MemorySegment.NULL

    override val handle: MemorySegment get() = window

    override val isOpen: Boolean get() = thread.isAlive && !closing.get()

    override fun <T> onThread(action: () -> T): T {
        if (Thread.currentThread() == thread) return action()
        check(isOpen) { "The window is closed" }
        val task = FutureTask(action)
        check(actions.offer(task)) { "The window has too many actions waiting" }
        val posted = Foreign.integer(user("PostMessageW"), listOf(window, RUN, 0L, 0L))
        if (posted == 0) {
            val _ = actions.remove(task)
            error("The window refused an action")
        }
        val done = runCatching { task.get(timeout.inWholeMilliseconds, TimeUnit.MILLISECONDS) }
        val failure = done.exceptionOrNull() ?: return done.getOrThrow()
        val _ = task.cancel(false)
        val cause = (failure as? ExecutionException)?.cause
        if (cause != null) throw cause
        error("The window did not run an action in time")
    }

    override fun close() {
        if (!closing.compareAndSet(false, true)) return
        if (Thread.currentThread() == thread) return Foreign.run(user("PostQuitMessage"), listOf(0))
        val _ = Foreign.integer(user("PostThreadMessageW"), listOf(threadId, QUIT, 0L, 0L))
        thread.join(timeout.inWholeMilliseconds)
    }

    override fun toString(): String = "Win32MessageWindow(scope=$scope, isOpen=$isOpen)"

    private fun answer(message: Int, wParam: Long, lParam: Long): Long? {
        if (message != RUN) return handler.handle(message, wParam, lParam)
        generateSequence { actions.poll() }.forEach(FutureTask<*>::run)
        return 0L
    }

    private fun loop() {
        Arena.ofConfined().use { arena ->
            val module = Foreign.pointer(kernel("GetModuleHandleW"), listOf(MemorySegment.NULL))
            val wideClass = arena.allocateFrom(className, Charsets.UTF_16LE)
            if (!register(arena, module, wideClass)) return abandon()
            val created = create(arena, module, wideClass)
            if (created.address() == 0L) {
                Foreign.run(user("UnregisterClassW"), listOf(wideClass, module))
                return abandon()
            }
            threadId = Foreign.integer(kernel("GetCurrentThreadId"), emptyList())
            window = created
            val _ = started.complete(created)
            if (!closing.get()) pump(arena)
            val _ = Foreign.integer(user("DestroyWindow"), listOf(created))
            windows.remove(created.address())
            val _ = Foreign.integer(user("UnregisterClassW"), listOf(wideClass, module))
        }
        closing.set(true)
        generateSequence { actions.poll() }.forEach { task -> task.cancel(false) }
    }

    private fun register(arena: Arena, module: MemorySegment, wideClass: MemorySegment): Boolean {
        val type = arena.allocate(CLASS_SIZE.toLong(), ValueLayout.ADDRESS.byteAlignment())
        type.set(ValueLayout.JAVA_INT, 0, CLASS_SIZE)
        type.set(ValueLayout.ADDRESS, CLASS_PROCEDURE, procedure)
        type.set(ValueLayout.ADDRESS, CLASS_INSTANCE, module)
        type.set(ValueLayout.ADDRESS, CLASS_NAME, wideClass)
        return Foreign.integer(user("RegisterClassExW"), listOf(type)) and ATOM_MASK != 0
    }

    private fun create(arena: Arena, module: MemorySegment, wideClass: MemorySegment): MemorySegment {
        val isTopLevel = scope == WindowScope.TopLevel
        val parent = MemorySegment.NULL.takeIf { isTopLevel } ?: MemorySegment.ofAddress(MESSAGE_PARENT)
        val extended = (TOOL_WINDOW or NO_ACTIVATE).takeIf { isTopLevel } ?: 0
        val style = POPUP.takeIf { isTopLevel } ?: 0
        val arguments = listOf(
            extended, wideClass, arena.allocateFrom(name, Charsets.UTF_16LE), style, 0, 0, 0, 0,
            parent, MemorySegment.NULL, module, MemorySegment.NULL,
        )
        creating.set(this)
        try {
            return Foreign.pointer(user("CreateWindowExW"), arguments)
        } finally {
            creating.remove()
        }
    }

    private fun pump(arena: Arena) {
        val message = arena.allocate(MESSAGE_SIZE, ValueLayout.ADDRESS.byteAlignment())
        val arguments = listOf(message, MemorySegment.NULL, 0, 0)
        while (Foreign.integer(user("GetMessageW"), arguments) > 0) {
            val _ = Foreign.long(user("DispatchMessageW"), listOf(message))
        }
    }

    private fun abandon() {
        closing.set(true)
        val _ = started.complete(MemorySegment.NULL)
    }

    companion object {
        private val counter: AtomicLong = AtomicLong()
        private val windows: MutableMap<Long, Win32MessageWindow> = ConcurrentHashMap()
        private val creating: ThreadLocal<Win32MessageWindow> = ThreadLocal()
        private val user32: SymbolLookup by lazy { Foreign.library("user32.dll") }
        private val kernel32: SymbolLookup by lazy { Foreign.library("kernel32.dll") }

        private val procedure: MemorySegment by lazy {
            val parameters = listOf(
                ValueLayout.ADDRESS,
                ValueLayout.JAVA_INT,
                ValueLayout.JAVA_LONG,
                ValueLayout.JAVA_LONG,
            )
            Foreign.callback(parameters, ValueLayout.JAVA_LONG) { arguments ->
                val answered = isolated { dispatched(arguments) }
                answered.getOrNull() ?: 0L
            }
        }

        fun open(name: String, scope: WindowScope, handler: MessageHandler, timeout: Duration): MessageWindow? {
            val window = Win32MessageWindow(name = name, scope = scope, handler = handler, timeout = timeout)
            window.thread.start()
            val created = runCatching { window.started.get(timeout.inWholeMilliseconds, TimeUnit.MILLISECONDS) }
            val handle = created.getOrNull()?.takeIf { found -> found.address() != 0L }
            if (handle == null) window.close()
            return window.takeIf { handle != null }
        }

        private fun dispatched(arguments: Array<Any?>): Long {
            val window = arguments[0] as? MemorySegment ?: MemorySegment.NULL
            val message = arguments[1] as? Int ?: 0
            val wParam = arguments[2] as? Long ?: 0L
            val lParam = arguments[3] as? Long ?: 0L
            val owner = windows[window.address()] ?: creating.get()?.also { found -> windows[window.address()] = found }
            val answered = owner?.let { found -> isolated { found.answer(message, wParam, lParam) }.getOrNull() }
            return answered ?: Foreign.long(user("DefWindowProcW"), listOf(window, message, wParam, lParam))
        }

        private fun user(name: String): MemorySegment = user32.find(name).orElseThrow()

        private fun kernel(name: String): MemorySegment = kernel32.find(name).orElseThrow()
    }
}
