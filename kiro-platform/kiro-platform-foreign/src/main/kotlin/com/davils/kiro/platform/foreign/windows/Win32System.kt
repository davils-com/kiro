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
import com.davils.kiro.platform.foreign.SystemLocale
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.MemoryLayout
import java.lang.foreign.MemorySegment
import java.lang.foreign.StructLayout
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val REASON_SIZE: Long = 32

private const val REASON_TEXT: Long = 8

private const val SIMPLE_STRING: Int = 0x1

private const val INVALID_HANDLE: Long = -1

private const val THIS_SESSION: Int = 0

private const val WINDOW_HANDLE: Int = 0

private const val NO_ERROR: Int = 0

private const val TRUE: Byte = 1

private const val ZONE_SIZE: Long = 432

private const val ZONE_KEY: Long = 172

private const val ZONE_KEY_SIZE: Long = 256

private const val ZONE_INVALID: Int = -1

private const val MAX_ZONE: Int = 128

private const val LOCALE_NAME_MAX_LENGTH: Int = 85

private const val MUI_LANGUAGE_NAME: Int = 0x8

private const val MAX_LANGUAGES: Int = 1_024

private const val WIDE: Long = 2

private const val NOT_TERMINATED: Int = -1

/**
 * [WindowsSystem] through `user32.dll`, `kernel32.dll`, `wtsapi32.dll` and `iphlpapi.dll`.
 *
 * @param timeout how long the start of a window and an action on its thread may take.
 * @param isNativeAllowed whether native code may run, [Foreign.isAllowed] unless a test of the real system says so.
 * @constructor Binds the functions; nothing is loaded before the first call.
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class Win32System(
    private val timeout: Duration = 5.seconds,
    private val isNativeAllowed: Boolean = Foreign.isAllowed,
) : WindowsSystem {
    @Suppress("MissingUseCall")
    override fun window(name: String, scope: WindowScope, handler: MessageHandler): MessageWindow? {
        WindowsSystem.checkReason(name)
        if (!isNativeAllowed) return null
        return Win32MessageWindow.open(name = name, scope = scope, handler = handler, timeout = timeout)
    }

    override fun followSessions(window: MessageWindow): AutoCloseable? {
        val end = answered { wts("WTSUnRegisterSessionNotification") } ?: return null
        val status = answered {
            Foreign.integer(wts("WTSRegisterSessionNotification"), listOf(window.handle, THIS_SESSION))
        }
        return AutoCloseable { Foreign.run(end, listOf(window.handle)) }.takeIf { status != null && status != 0 }
    }

    override fun followSuspend(window: MessageWindow): AutoCloseable? {
        val end = answered { user("UnregisterSuspendResumeNotification") } ?: return null
        val registration = answered {
            Foreign.pointer(user("RegisterSuspendResumeNotification"), listOf(window.handle, WINDOW_HANDLE))
        }
        val found = registration?.takeIf { handle -> handle.address() != 0L }
        return found?.let { handle -> AutoCloseable { Foreign.run(end, listOf(handle)) } }
    }

    override fun powerRequest(reason: String): PowerRequest? {
        WindowsSystem.checkReason(reason)
        val request = answered {
            Arena.ofConfined().use { arena ->
                val context = arena.allocate(REASON_SIZE, ValueLayout.ADDRESS.byteAlignment())
                context.set(ValueLayout.JAVA_INT, Int.SIZE_BYTES.toLong(), SIMPLE_STRING)
                context.set(ValueLayout.ADDRESS, REASON_TEXT, arena.allocateFrom(reason, Charsets.UTF_16LE))
                Foreign.pointer(kernel("PowerCreateRequest"), listOf(context))
            }
        } ?: return null
        val isCreated = request.address() != INVALID_HANDLE && request.address() != 0L
        return request.takeIf { isCreated }?.let(::Win32PowerRequest)
    }

    override fun blockShutdown(window: MessageWindow, reason: String): AutoCloseable? {
        WindowsSystem.checkReason(reason)
        val created = answered {
            window.onThread {
                Arena.ofConfined().use { arena ->
                    val text = arena.allocateFrom(reason, Charsets.UTF_16LE)
                    Foreign.integer(user("ShutdownBlockReasonCreate"), listOf(window.handle, text))
                }
            }
        }
        val isCreated = created?.let { status -> status != 0 } == true
        val destroy = AutoCloseable {
            val function = user("ShutdownBlockReasonDestroy")
            val _ = isolated { window.onThread { Foreign.integer(function, listOf(window.handle)) } }
        }
        return destroy.takeIf { isCreated }
    }

    override fun followNetwork(listener: (NetworkHint) -> Unit): AutoCloseable? {
        val id = ids.incrementAndGet()
        listeners[id] = listener
        val handle = answered {
            Arena.ofConfined().use { arena ->
                val target = arena.allocate(ValueLayout.ADDRESS)
                val arguments = listOf(changed, MemorySegment.ofAddress(id), TRUE, target)
                val status = Foreign.integer(network("NotifyNetworkConnectivityHintChange"), arguments)
                target.get(ValueLayout.ADDRESS, 0).takeIf { status == NO_ERROR }
            }
        }
        if (handle == null) {
            val _ = listeners.remove(id)
        }
        return handle?.let { found ->
            AutoCloseable {
                val _ = Foreign.integer(network("CancelMibChangeNotify2"), listOf(found))
                val _ = listeners.remove(id)
            }
        }
    }

    override fun allowForeground(processId: Int): Boolean {
        val status = answered { Foreign.integer(user("AllowSetForegroundWindow"), listOf(processId)) }
        return status != null && status != 0
    }

    override fun timeZone(): String? = answered {
        Arena.ofConfined().use { arena ->
            val info = arena.allocate(ZONE_SIZE, Int.SIZE_BYTES.toLong())
            val found = Foreign.integer(kernel("GetDynamicTimeZoneInformation"), listOf(info))
            val key = info.asSlice(ZONE_KEY, ZONE_KEY_SIZE).getString(0, Charsets.UTF_16LE)
            val isKnown = found != ZONE_INVALID && key.isNotEmpty()
            key.takeIf { isKnown }?.let { name -> ianaOf(arena, name) }
        }
    }

    override fun locale(): SystemLocale? = answered {
        Arena.ofConfined().use { arena ->
            val name = arena.allocate(LOCALE_NAME_MAX_LENGTH * WIDE)
            val length = Foreign.integer(kernel("GetUserDefaultLocaleName"), listOf(name, LOCALE_NAME_MAX_LENGTH))
            val locale = name.getString(0, Charsets.UTF_16LE).takeIf { length > 0 }
            val languages = languagesOf(arena)
            val parts = locale?.split('-').orEmpty()
            val region = parts.drop(1).lastOrNull { part -> part.length == 2 || part.length == 3 }
            SystemLocale(languages = languages, region = region).takeUnless { languages.isEmpty() && locale == null }
        }
    }

    override fun toString(): String = "Win32System(listeners=${listeners.size})"

    private fun <T : Any> answered(call: () -> T?): T? {
        if (!isNativeAllowed) return null
        return isolated(call).getOrNull()
    }

    private fun languagesOf(arena: Arena): List<String> {
        val count = arena.allocate(ValueLayout.JAVA_INT)
        val size = arena.allocate(ValueLayout.JAVA_INT)
        val function = kernel("GetUserPreferredUILanguages")
        val isSized = Foreign.integer(function, listOf(MUI_LANGUAGE_NAME, count, MemorySegment.NULL, size)) != 0
        val characters = size.get(ValueLayout.JAVA_INT, 0)
        if (!isSized || characters !in 1..MAX_LANGUAGES) return emptyList()
        val buffer = arena.allocate(characters * WIDE)
        val isRead = Foreign.integer(function, listOf(MUI_LANGUAGE_NAME, count, buffer, size)) != 0
        val read = String(buffer.toArray(ValueLayout.JAVA_CHAR))
        val text = read.takeIf { isRead }.orEmpty()
        return text.split('\u0000').filter(String::isNotEmpty)
    }

    private fun ianaOf(arena: Arena, windowsName: String): String? {
        val icu = runCatching { Foreign.library("icu.dll") }.getOrNull()
        val convert = icu?.find("ucal_getTimeZoneIDForWindowsID")?.orElse(null) ?: return null
        val name = arena.allocateFrom(windowsName, Charsets.UTF_16LE)
        val target = arena.allocate(MAX_ZONE * WIDE)
        val status = arena.allocate(ValueLayout.JAVA_INT)
        val arguments = listOf(name, NOT_TERMINATED, MemorySegment.NULL, target, MAX_ZONE, status)
        val length = Foreign.integer(convert, arguments)
        val isFound = status.get(ValueLayout.JAVA_INT, 0) <= 0 && length in 1 until MAX_ZONE
        val characters = target.asSlice(0, length.coerceIn(minimumValue = 0, maximumValue = MAX_ZONE) * WIDE)
        return String(characters.toArray(ValueLayout.JAVA_CHAR)).takeIf { isFound }
    }

    private companion object {
        val Hint: StructLayout = MemoryLayout.structLayout(
            ValueLayout.JAVA_INT.withName("level"),
            ValueLayout.JAVA_INT.withName("cost"),
            ValueLayout.JAVA_BYTE.withName("approaching"),
            ValueLayout.JAVA_BYTE.withName("over"),
            ValueLayout.JAVA_BYTE.withName("roaming"),
            MemoryLayout.paddingLayout(1),
        )
        val ids: AtomicLong = AtomicLong()
        val listeners: MutableMap<Long, (NetworkHint) -> Unit> = ConcurrentHashMap()
        val user32: SymbolLookup by lazy { Foreign.library("user32.dll") }
        val kernel32: SymbolLookup by lazy { Foreign.library("kernel32.dll") }
        val wtsapi32: SymbolLookup by lazy { Foreign.library("wtsapi32.dll") }
        val iphlpapi: SymbolLookup by lazy { Foreign.library("iphlpapi.dll") }

        val changed: MemorySegment by lazy {
            Foreign.callback(listOf(ValueLayout.ADDRESS, Hint)) { arguments ->
                val _ = isolated {
                    told(context = arguments[0] as? MemorySegment, hint = arguments[1] as? MemorySegment)
                }
                null
            }
        }

        fun told(context: MemorySegment?, hint: MemorySegment?) {
            val listener = context?.let { found -> listeners[found.address()] } ?: return
            val bytes = hint?.reinterpret(Hint.byteSize()) ?: return
            listener(
                NetworkHint(
                    level = ConnectivityLevel.of(bytes.get(ValueLayout.JAVA_INT, 0)),
                    cost = ConnectivityCost.of(bytes.get(ValueLayout.JAVA_INT, Int.SIZE_BYTES.toLong())),
                    isApproachingDataLimit = flag(bytes, "approaching"),
                    isOverDataLimit = flag(bytes, "over"),
                    isRoaming = flag(bytes, "roaming"),
                ),
            )
        }

        fun flag(hint: MemorySegment, name: String): Boolean {
            val offset = Hint.byteOffset(MemoryLayout.PathElement.groupElement(name))
            return hint.get(ValueLayout.JAVA_BYTE, offset) != 0.toByte()
        }

        fun user(name: String): MemorySegment = user32.find(name).orElseThrow()

        fun kernel(name: String): MemorySegment = kernel32.find(name).orElseThrow()

        fun wts(name: String): MemorySegment = wtsapi32.find(name).orElseThrow()

        fun network(name: String): MemorySegment = iphlpapi.find(name).orElseThrow()
    }

    @DavilsPlatformBinding
    private class Win32PowerRequest(private val request: MemorySegment) : PowerRequest {
        private val kinds: MutableSet<PowerRequestKind> = ConcurrentHashMap.newKeySet()

        @Volatile
        private var isClosed: Boolean = false

        override fun set(kind: PowerRequestKind): Boolean {
            if (isClosed) return false
            val isSet = Foreign.integer(kernel("PowerSetRequest"), listOf(request, kind.code)) != 0
            if (isSet) kinds += kind
            return isSet
        }

        override fun clear(kind: PowerRequestKind): Boolean {
            if (isClosed) return false
            kinds -= kind
            return Foreign.integer(kernel("PowerClearRequest"), listOf(request, kind.code)) != 0
        }

        @Synchronized
        override fun close() {
            if (isClosed) return
            kinds.toList().forEach(::clear)
            isClosed = true
            val _ = Foreign.integer(kernel("CloseHandle"), listOf(request))
        }

        override fun toString(): String = "PowerRequest(kinds=${kinds.size}, isClosed=$isClosed)"
    }
}
