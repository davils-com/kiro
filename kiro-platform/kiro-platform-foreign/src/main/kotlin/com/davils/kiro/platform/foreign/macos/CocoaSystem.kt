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

package com.davils.kiro.platform.foreign.macos

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.SystemLocale
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val IO_KIT: String = "/System/Library/Frameworks/IOKit.framework/IOKit"

private const val FOUNDATION: String = "/System/Library/Frameworks/Foundation.framework/Foundation"

private const val APP_KIT: String = "/System/Library/Frameworks/AppKit.framework/AppKit"

private const val OBSERVER: String = "KiroNotificationObserver"

private const val RECEIVE: String = "notified:"

private const val PARAMETERS: Int = 3

private const val SUCCESS: Int = 0

private const val LEVEL_ON: Int = 255

private const val DELIVER_IMMEDIATELY: Long = 4

private const val NETWORK: String = "/System/Library/Frameworks/Network.framework/Network"

private const val MAX_NAME: Int = 128

private const val MAX_LANGUAGES: Int = 16

private const val BYTE_MASK: Int = 0xFF

/**
 * [MacosSystem] through IOKit, Foundation and AppKit. It owns a run loop on a thread of its own for its observers,
 * started with the first one, and [close] removes every observer and ends the loop.
 *
 * @param timeout how long the start of the run loop, an action on it and a teardown may take.
 * @param isNativeAllowed whether native code may run, [Foreign.isAllowed] unless a test of the real system says so.
 * @constructor Binds the functions; nothing is loaded before the first call.
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class CocoaSystem(
    private val timeout: Duration = 5.seconds,
    private val isNativeAllowed: Boolean = Foreign.isAllowed,
) : MacosSystem, AutoCloseable {
    private val observations: MutableSet<AutoCloseable> = ConcurrentHashMap.newKeySet()

    @Volatile
    private var runLoop: RunLoopThread? = null

    @Suppress("MissingUseCall")
    override fun followPower(listener: PowerListener): PowerRegistration? {
        val queue = DispatchQueue.create("com.davils.kiro.power", isNativeAllowed) ?: return null
        val registration = registered(queue, listener)
        if (registration == null) queue.close()
        return registration
    }

    override fun preventSleep(assertion: SleepAssertion, reason: String): AutoCloseable? {
        MacosSystem.checkReason(reason)
        if (!isNativeAllowed) return null
        val type = CoreFoundation.string(assertion.type)
        val name = CoreFoundation.string(reason)
        val created = Arena.ofConfined().use { arena ->
            val id = arena.allocate(ValueLayout.JAVA_INT)
            val status = Foreign.integer(ioKit("IOPMAssertionCreateWithName"), listOf(type, LEVEL_ON, name, id))
            id.get(ValueLayout.JAVA_INT, 0).takeIf { status == SUCCESS }
        }
        CoreFoundation.release(type)
        CoreFoundation.release(name)
        return created?.let(::assertionOf)
    }

    @Suppress("MissingUseCall")
    override fun observe(center: NotificationCenter, name: String, listener: () -> Unit): AutoCloseable? {
        MacosSystem.checkReason(name)
        val loop = loopOrNull() ?: return null
        val registered = isolated { loop.onThread { ObjectiveC.pooled { registered(center, name, listener) } } }
        val observer = registered.getOrNull()?.takeUnless(ObjectiveC::isNil)
        return observer?.let { found -> observationOf(loop, center, found) }
    }

    @Suppress("MissingUseCall")
    override fun followNetwork(listener: (NetworkPath) -> Unit): AutoCloseable? {
        val queue = DispatchQueue.create("com.davils.kiro.network", isNativeAllowed) ?: return null
        val monitor = Foreign.pointer(network("nw_path_monitor_create"), emptyList())
        if (ObjectiveC.isNil(monitor)) queue.close()
        return monitor.takeUnless(ObjectiveC::isNil)?.let { found -> monitorOf(found, queue, listener) }
    }

    override fun timeZone(): String? {
        if (!isNativeAllowed) return null
        Foreign.run(CoreFoundation.symbol("CFTimeZoneResetSystem"), emptyList())
        val zone = Foreign.pointer(CoreFoundation.symbol("CFTimeZoneCopySystem"), emptyList())
        return zone.takeUnless(ObjectiveC::isNil)?.let(::nameOf)
    }

    override fun locale(): SystemLocale? {
        if (!isNativeAllowed) return null
        val anyApplication = CoreFoundation.named("kCFPreferencesAnyApplication")
        val _ = Foreign.integer(CoreFoundation.symbol("CFPreferencesAppSynchronize"), listOf(anyApplication))
        val languages = preference("AppleLanguages", anyApplication) { found ->
            CoreFoundation.texts(found, maxCount = MAX_LANGUAGES, maxLength = MAX_NAME)
        }
        val locale = preference("AppleLocale", anyApplication) { found -> CoreFoundation.text(found, MAX_NAME) }
        val region = locale?.run { substringBefore('@').substringAfter('_', missingDelimiterValue = "") }
        val found = SystemLocale(languages = languages.orEmpty(), region = region?.ifEmpty { null })
        return found.takeUnless { languages == null && locale == null }
    }

    /**
     * Removes every observer and ends the run loop.
     *
     * @since 1.0.0
     */
    @Synchronized
    override fun close() {
        observations.toList().forEach(AutoCloseable::close)
        runLoop?.close()
        runLoop = null
    }

    /**
     * Shows the number of observers.
     *
     * @return the system as text.
     * @since 1.0.0
     */
    override fun toString(): String = "CocoaSystem(observers=${observations.size})"

    private fun monitorOf(
        monitor: MemorySegment,
        queue: DispatchQueue,
        listener: (NetworkPath) -> Unit,
    ): AutoCloseable {
        val handler = ObjectiveC.block(pathChanged)
        paths[handler.address()] = listener
        Foreign.run(network("nw_path_monitor_set_update_handler"), listOf(monitor, handler))
        Foreign.run(network("nw_path_monitor_set_queue"), listOf(monitor, queue.queue))
        Foreign.run(network("nw_path_monitor_start"), listOf(monitor))
        val isCancelled = AtomicBoolean(false)
        return AutoCloseable {
            if (isCancelled.compareAndSet(false, true)) {
                Foreign.run(network("nw_path_monitor_cancel"), listOf(monitor))
                val _ = paths.remove(handler.address())
                Foreign.run(network("nw_release"), listOf(monitor))
                queue.close()
            }
        }
    }

    private fun nameOf(zone: MemorySegment): String? {
        val name = Foreign.pointer(CoreFoundation.symbol("CFTimeZoneGetName"), listOf(zone))
        val text = CoreFoundation.text(name, MAX_NAME)
        CoreFoundation.release(zone)
        return text
    }

    private fun <T> preference(key: String, application: MemorySegment, read: (MemorySegment) -> T?): T? {
        val name = CoreFoundation.string(key)
        val value = Foreign.pointer(CoreFoundation.symbol("CFPreferencesCopyAppValue"), listOf(name, application))
        CoreFoundation.release(name)
        if (ObjectiveC.isNil(value)) return null
        val found = isolated { read(value) }
        CoreFoundation.release(value)
        return found.getOrNull()
    }

    @Suppress("MissingUseCall")
    private fun registered(queue: DispatchQueue, listener: PowerListener): IoKitRegistration? {
        val id = ids.incrementAndGet()
        val registration = Arena.ofConfined().use { arena ->
            val port = arena.allocate(ValueLayout.ADDRESS)
            val notifier = arena.allocate(ValueLayout.JAVA_INT)
            val arguments = listOf(MemorySegment.ofAddress(id), port, powerChanged, notifier)
            val root = Foreign.integer(ioKit("IORegisterForSystemPower"), arguments)
            val found = port.get(ValueLayout.ADDRESS, 0)
            val held = notifier.get(ValueLayout.JAVA_INT, 0)
            IoKitRegistration(
                id = id,
                root = root,
                port = found,
                notifier = held,
                queue = queue,
                listener = listener,
                timeout = timeout,
            ).takeIf { root != 0 }
        } ?: return null
        registrations[id] = registration
        Foreign.run(ioKit("IONotificationPortSetDispatchQueue"), listOf(registration.port, queue.queue))
        return registration
    }

    private fun assertionOf(id: Int): AutoCloseable {
        val isReleased = AtomicBoolean(false)
        return AutoCloseable {
            if (isReleased.compareAndSet(false, true)) {
                val _ = Foreign.integer(ioKit("IOPMAssertionRelease"), listOf(id))
            }
        }
    }

    @Suppress("MissingUseCall")
    private fun observationOf(loop: RunLoopThread, center: NotificationCenter, observer: MemorySegment): AutoCloseable {
        val isRemoved = AtomicBoolean(false)
        val observation = object : AutoCloseable {
            override fun close() {
                if (!isRemoved.compareAndSet(false, true)) return
                observations -= this
                val _ = isolated { loop.onThread { ObjectiveC.pooled { removed(center, observer) } } }
            }
        }
        observations += observation
        return observation
    }

    @Synchronized
    @Suppress("MissingUseCall")
    private fun loopOrNull(): RunLoopThread? {
        val running = runLoop?.takeIf(RunLoopThread::isOpen)
        if (running != null) return running
        val started = RunLoopThread.start(timeout, isNativeAllowed)
        runLoop = started
        return started
    }

    private fun registered(center: NotificationCenter, name: String, listener: () -> Unit): MemorySegment {
        val observer = ObjectiveC.ask(observerType, "new")
        if (ObjectiveC.isNil(observer)) return observer
        observers[observer.address()] = listener
        builtOn({ dropped(observer) }) { add(observer, center, name) }
        return observer
    }

    private fun add(observer: MemorySegment, center: NotificationCenter, name: String) {
        val receiver = centerOf(center)
        val selector = ObjectiveC.selector(RECEIVE)
        val text = ObjectiveC.string(name)
        val isDistributed = center == NotificationCenter.Distributed
        if (isDistributed) {
            val message = "addObserver:selector:name:object:suspensionBehavior:"
            ObjectiveC.tell(receiver, message, observer, selector, text, MemorySegment.NULL, DELIVER_IMMEDIATELY)
        }
        if (!isDistributed) {
            ObjectiveC.tell(receiver, "addObserver:selector:name:object:", observer, selector, text, MemorySegment.NULL)
        }
    }

    private fun dropped(observer: MemorySegment) {
        val _ = observers.remove(observer.address())
        ObjectiveC.release(observer)
    }

    private fun removed(center: NotificationCenter, observer: MemorySegment) {
        val _ = observers.remove(observer.address())
        ObjectiveC.tell(centerOf(center), "removeObserver:", observer)
        ObjectiveC.release(observer)
    }

    private fun centerOf(center: NotificationCenter): MemorySegment {
        val _ = Foreign.library(FOUNDATION)
        return when (center) {
            NotificationCenter.Default -> ObjectiveC.ask(ObjectiveC.type("NSNotificationCenter"), "defaultCenter")
            NotificationCenter.Workspace -> workspaceCenter()
            NotificationCenter.Distributed -> distributedCenter()
        }
    }

    private fun distributedCenter(): MemorySegment =
        ObjectiveC.ask(ObjectiveC.type("NSDistributedNotificationCenter"), "defaultCenter")

    private fun workspaceCenter(): MemorySegment {
        val _ = Foreign.library(APP_KIT)
        val workspace = ObjectiveC.ask(ObjectiveC.type("NSWorkspace"), "sharedWorkspace")
        return ObjectiveC.ask(workspace, "notificationCenter")
    }

    @DavilsPlatformBinding
    private class IoKitRegistration(
        private val id: Long,
        private val root: Int,
        val port: MemorySegment,
        private val notifier: Int,
        private val queue: DispatchQueue,
        val listener: PowerListener,
        private val timeout: Duration,
    ) : PowerRegistration {
        private val isClosed: AtomicBoolean = AtomicBoolean(false)

        override fun allow(notification: Long): Boolean =
            !isClosed.get() && Foreign.integer(ioKit("IOAllowPowerChange"), listOf(root, notification)) == SUCCESS

        override fun cancel(notification: Long): Boolean =
            !isClosed.get() && Foreign.integer(ioKit("IOCancelPowerChange"), listOf(root, notification)) == SUCCESS

        override fun close() {
            if (!isClosed.compareAndSet(false, true)) return
            registrations.remove(id)
            val ended = CountDownLatch(1)
            val isQueued = queue.async {
                release()
                ended.countDown()
            }
            if (!isQueued) release()
            val _ = ended.await(timeout.inWholeMilliseconds, TimeUnit.MILLISECONDS)
            queue.close()
        }

        override fun toString(): String = "PowerRegistration(isClosed=${isClosed.get()})"

        private fun release() {
            Arena.ofConfined().use { arena ->
                val held = arena.allocate(ValueLayout.JAVA_INT)
                held.set(ValueLayout.JAVA_INT, 0, notifier)
                val _ = Foreign.integer(ioKit("IODeregisterForSystemPower"), listOf(held))
            }
            val _ = Foreign.integer(ioKit("IOServiceClose"), listOf(root))
            Foreign.run(ioKit("IONotificationPortDestroy"), listOf(port))
        }
    }

    private companion object {
        val ids: AtomicLong = AtomicLong()
        val registrations: MutableMap<Long, IoKitRegistration> = ConcurrentHashMap()
        val observers: MutableMap<Long, () -> Unit> = ConcurrentHashMap()
        val paths: MutableMap<Long, (NetworkPath) -> Unit> = ConcurrentHashMap()
        val ioKitLibrary: SymbolLookup by lazy { Foreign.library(IO_KIT) }
        val networkLibrary: SymbolLookup by lazy { Foreign.library(NETWORK) }

        val pathChanged: MemorySegment by lazy {
            Foreign.callback(listOf(ValueLayout.ADDRESS, ValueLayout.ADDRESS)) { arguments ->
                val _ = isolated {
                    pathOf(block = arguments[0] as? MemorySegment, path = arguments[1] as? MemorySegment)
                }
                null
            }
        }

        val powerChanged: MemorySegment by lazy {
            val parameters = listOf(
                ValueLayout.ADDRESS,
                ValueLayout.JAVA_INT,
                ValueLayout.JAVA_INT,
                ValueLayout.ADDRESS,
            )
            Foreign.callback(parameters) { arguments ->
                val _ = isolated {
                    told(
                        context = arguments[0] as? MemorySegment,
                        code = arguments[2] as? Int,
                        argument = arguments[3] as? MemorySegment,
                    )
                }
                null
            }
        }

        val observerType: MemorySegment by lazy {
            val receive = Foreign.callback(List(PARAMETERS) { ValueLayout.ADDRESS }) { arguments ->
                val observer = arguments[0] as? MemorySegment
                val _ = isolated { observer?.let { found -> observers[found.address()] }?.invoke() }
                null
            }
            ObjectiveC.subclass(name = OBSERVER, types = "v@:@", methods = mapOf(RECEIVE to receive))
        }

        fun told(context: MemorySegment?, code: Int?, argument: MemorySegment?) {
            val registration = context?.let { found -> registrations[found.address()] } ?: return
            val message = code?.let(PowerMessage::of) ?: return
            val notification = argument?.address() ?: 0L
            val handled = isolated { registration.listener.told(message, notification) }
            if (handled.isFailure && message.isAnswered) {
                val _ = registration.allow(notification)
            }
        }

        fun ioKit(name: String): MemorySegment = ioKitLibrary.find(name).orElseThrow()

        fun network(name: String): MemorySegment = networkLibrary.find(name).orElseThrow()

        fun pathOf(block: MemorySegment?, path: MemorySegment?) {
            val listener = block?.let { found -> paths[found.address()] } ?: return
            val found = path?.takeUnless(ObjectiveC::isNil) ?: return
            listener(
                NetworkPath(
                    status = PathStatus.of(Foreign.integer(network("nw_path_get_status"), listOf(found))),
                    isExpensive = flag(function = network("nw_path_is_expensive"), path = found),
                    isConstrained = flag(function = network("nw_path_is_constrained"), path = found),
                ),
            )
        }

        fun flag(function: MemorySegment, path: MemorySegment): Boolean =
            Foreign.integer(function, listOf(path)) and BYTE_MASK != 0
    }
}
