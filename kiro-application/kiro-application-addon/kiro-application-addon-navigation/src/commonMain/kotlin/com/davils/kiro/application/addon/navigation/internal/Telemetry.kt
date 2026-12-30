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

package com.davils.kiro.application.addon.navigation.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kiro.application.addon.navigation.NavigationEvent
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationRequest
import com.davils.kiro.application.addon.navigation.link.internal.LinkObserver
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.LinkRefusal
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.internal.ForeignCall
import com.davils.kiro.application.addon.navigation.stack.internal.NavigationObserver
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.WindowRequest
import com.davils.kiro.application.addon.navigation.window.internal.WindowObserver
import com.davils.kiro.application.addon.navigation.workspace.ViewChange
import com.davils.kiro.application.addon.navigation.workspace.internal.ViewSummary
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.knot.failure.FailureOrigin
import com.davils.kollect.core.trace.Span
import com.davils.kollect.core.trace.SpanOutcome
import com.davils.konfetti.core.publish.Emitter
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.log
import com.davils.kore.kheck.record.LogEventBuilder
import kotlin.time.Duration

internal class Telemetry(private val context: AddonContext) : WindowObserver, LinkObserver {
    private val emitter: Emitter<NavigationEvent> = Emitter(context.events, NavigationEvent.TOPIC)
    private val meters: Meters = Meters(context.meters)

    val pages: NavigationObserver = NavigationObserver.NONE

    override fun opened(window: WindowHandle, count: Int) {
        meters.opened(count)
        emit { NavigationEvent.WindowOpened(window = window.id, kind = window.kind.id) }
        write(LogLevel.Info) {
            window(window)
            "A window opened"
        }
    }

    override fun closed(window: WindowHandle, reason: LeaveReason, count: Int) {
        meters.opened(count)
        emit { NavigationEvent.WindowClosed(window = window.id, kind = window.kind.id, reason = reason) }
        write(LogLevel.Info) {
            window(window)
            field(name = REASON, value = reason.name)
            "A window closed"
        }
    }

    override fun viewChanged(window: WindowHandle, view: ViewSummary) {
        emit { NavigationEvent.ViewChanged(window = window.id, destination = view.destination, change = view.change) }
        val level = LogLevel.Warn.takeIf { view.change in FAILURES } ?: LogLevel.Info
        write(level) {
            window(window)
            field(name = VIEW, value = view.id)
            field(name = DESTINATION, value = view.destination)
            field(name = CHANGE, value = view.change.name)
            "A view of a workspace changed"
        }
    }

    override fun viewDenied(window: WindowHandle, destination: String, denial: Denial) {
        emit { NavigationEvent.Denied(window = window.id, destination = destination, denial = denial) }
        write(LogLevel.Info) {
            window(window)
            field(name = DESTINATION, value = destination)
            field(name = DENIAL, value = denial.code)
            "A navigation was denied"
        }
    }

    override fun pagesOf(window: WindowHandle, base: NavigationObserver): NavigationObserver = Pages(window)

    override fun rejected(refusal: LinkRefusal) {
        emit { NavigationEvent.LinkRejected(refusal) }
        write(LogLevel.Warn) {
            field(name = REFUSAL, value = refusal.name)
            "A link was refused"
        }
    }

    override fun unknown() {
        write(LogLevel.Info) { "A link matched no destination" }
    }

    fun restored(windows: Int) {
        emit { NavigationEvent.Restored(windows) }
        write(LogLevel.Info) {
            field(name = WINDOWS, value = windows)
            "A snapshot was restored"
        }
    }

    override fun refused(refusal: SnapshotRefusal) {
        write(LogLevel.Warn) {
            field(name = REFUSAL, value = refusal.name)
            "A snapshot was refused"
        }
    }

    fun notOpened(result: WindowOpenResult) {
        write(LogLevel.Error) {
            field(name = CAUSE, value = "$result")
            "The first window did not open, the application runs without a window"
        }
    }

    fun notFollowed() {
        write(LogLevel.Warn) {
            "The navigation cannot follow the lifecycle of the addons; its keys end when Shortcuts is loaded anew"
        }
    }

    fun cutOff(actions: Int) {
        if (actions == 0) return
        write(LogLevel.Warn) {
            field(name = ACTIONS, value = actions)
            "Actions of a menu still ran when the navigation stopped and were cancelled"
        }
    }

    override fun storeFailed(operation: String, cause: Throwable?) {
        write(LogLevel.Warn) {
            field(name = OPERATION, value = operation)
            field(name = CAUSE, value = shownCause(cause))
            "The snapshot store failed"
        }
        report(call = "store-$operation", cause = cause)
    }

    override fun externalFailed(destination: Destination<*, *>, cause: Throwable) {
        contained(call = ForeignCall.ExternalLink, window = null, destination = destination, cause = cause)
    }

    fun navigating(request: NavigationRequest): Span {
        val span = context.tracer.start(NAVIGATE_SPAN)
        span.attribute(key = DESTINATION_ATTRIBUTE, value = request.destination.id)
        span.attribute(key = KIND_ATTRIBUTE, value = request.kind.name)
        return span
    }

    fun opening(request: WindowRequest): Span {
        val span = context.tracer.start(WINDOW_SPAN)
        span.attribute(key = DESTINATION_ATTRIBUTE, value = request.destination.id)
        span.attribute(key = WINDOW_KIND_ATTRIBUTE, value = request.kind.id)
        return span
    }

    fun navigated(span: Span, result: NavigationResult) {
        span.attribute(key = RESULT_ATTRIBUTE, value = labelOf(result))
        span.end(SpanOutcome.Ok.takeIf { result.isSuccess } ?: SpanOutcome.Error)
    }

    fun opened(span: Span, result: WindowOpenResult) {
        span.end(SpanOutcome.Ok.takeIf { result.isSuccess } ?: SpanOutcome.Error)
    }

    fun timedOut(pipeline: String) {
        write(LogLevel.Warn) {
            field(name = PIPELINE, value = pipeline)
            "A run of a pipeline of the navigation timed out"
        }
    }

    override fun toString(): String = "Telemetry(${context.id.value})"

    private fun contained(
        call: ForeignCall,
        window: WindowHandle?,
        destination: Destination<*, *>?,
        cause: Throwable?,
    ) {
        report(call = call.label, cause = cause)
        if (call.isFrequent) return
        write(LogLevel.Warn) {
            window?.let { found -> window(found) }
            destination?.let { found -> field(name = DESTINATION, value = found.id) }
            field(name = CALL, value = call.label)
            field(name = CAUSE, value = shownCause(cause))
            "Code of the application failed and was contained"
        }
    }

    private fun report(call: String, cause: Throwable?) {
        val failure = cause ?: return
        context.failures.submit(failure, FailureOrigin.Component(kind = ORIGIN, name = call))
    }

    private fun emit(event: () -> NavigationEvent) {
        val _ = emitter.emit(event)
    }

    private inline fun write(level: LogLevel, crossinline event: LogEventBuilder.() -> String) {
        val logger = context.logger
        val isEnabled = isolated { logger.isEnabled(level) }.getOrDefault(false)
        if (!isEnabled) return
        val _ = isolated { logger.log(level) { event() } }
    }

    private fun LogEventBuilder.window(window: WindowHandle) {
        field(name = WINDOW, value = window.id.value.toString())
        field(name = KIND, value = window.kind.id)
        window.part?.let { part -> field(name = PART, value = part) }
    }

    private inner class Pages(private val window: WindowHandle) : NavigationObserver {
        override fun settled(request: NavigationRequest, result: NavigationResult) {
            meters.requested(labelOf(result))
            val stack = window.pages.stack.value
            meters.deep(stack.entries.size)
            val destination = request.destination.id
            val id = window.id
            when (result) {
                is NavigationResult.Navigated -> {
                    navigated(request = request, destination = result.entry.destination)
                }

                is NavigationResult.Redirected -> {
                    emit {
                        NavigationEvent.Redirected(
                            window = id,
                            from = result.from.id,
                            destination = result.entry.destination.id,
                        )
                    }
                }

                is NavigationResult.Denied -> {
                    viewDenied(window = window, destination = destination, denial = result.denial)
                }

                is NavigationResult.Blocked -> {
                    emit { NavigationEvent.Blocked(window = id, destination = destination) }
                }

                NavigationResult.NotFound, is NavigationResult.TimedOut, is NavigationResult.Failed,
                NavigationResult.Busy, NavigationResult.NoHistory, NavigationResult.Cancelled,
                -> {}
            }
        }

        override fun closed(entry: Entry, reason: LeaveReason) = Unit

        override fun closeFailed(entry: Entry, cause: Throwable?) {
            write(LogLevel.Warn) {
                window(window)
                field(name = DESTINATION, value = entry.destination.id)
                field(name = CAUSE, value = shownCause(cause))
                "The close of an entry failed"
            }
            report(call = CLOSE_HANDLER, cause = cause)
        }

        override fun contained(call: ForeignCall, destination: Destination<*, *>?, cause: Throwable?) {
            contained(call = call, window = window, destination = destination, cause = cause)
        }

        override fun revoked(entries: List<Entry>) {
            emit { NavigationEvent.Revoked(window = window.id, entries = entries.size) }
            cut(entries = entries.size, message = "Entries were revoked")
        }

        override fun withdrawn(entries: List<Entry>) {
            emit { NavigationEvent.Withdrawn(window = window.id, entries = entries.size) }
            cut(entries = entries.size, message = "Entries were withdrawn")
        }

        override fun guarded(destination: Destination<*, *>, elapsed: Duration) {
            meters.guarded(destination = destination.id, elapsed = elapsed)
        }

        override fun conditionEntered(destination: Destination<*, *>) {
            emit { NavigationEvent.ConditionEntered(window = window.id, destination = destination.id) }
            condition(destination = destination, message = "A reactive redirect began")
        }

        override fun conditionLeft(destination: Destination<*, *>) {
            emit { NavigationEvent.ConditionLeft(window = window.id, destination = destination.id) }
            condition(destination = destination, message = "A reactive redirect ended")
        }

        override fun conditionFailed(cause: Throwable) {
            write(LogLevel.Warn) {
                window(window)
                field(name = CAUSE, value = shownCause(cause))
                "The condition of a reactive redirect failed"
            }
            report(call = CONDITION, cause = cause)
        }

        override fun toString(): String = "Pages(${window.id})"

        private fun navigated(request: NavigationRequest, destination: Destination<*, *>) {
            emit { NavigationEvent.Navigated(window = window.id, destination = destination.id, kind = request.kind) }
            write(LogLevel.Debug) {
                window(window)
                field(name = DESTINATION, value = destination.id)
                field(name = KIND, value = request.kind.name)
                "A page router navigated"
            }
        }

        private fun cut(entries: Int, message: String) {
            write(LogLevel.Info) {
                window(window)
                field(name = ENTRIES, value = entries)
                message
            }
        }

        private fun condition(destination: Destination<*, *>, message: String) {
            write(LogLevel.Info) {
                window(window)
                field(name = DESTINATION, value = destination.id)
                message
            }
        }
    }

    private companion object {
        const val NAVIGATE_SPAN: String = "kiro.navigation.navigate"
        const val WINDOW_SPAN: String = "kiro.navigation.window"
        const val DESTINATION_ATTRIBUTE: String = "kiro.navigation.destination"
        const val KIND_ATTRIBUTE: String = "kiro.navigation.kind"
        const val WINDOW_KIND_ATTRIBUTE: String = "kiro.navigation.window-kind"
        const val RESULT_ATTRIBUTE: String = "kiro.navigation.result"
        const val WINDOW: String = "window"
        const val KIND: String = "kind"
        const val REASON: String = "reason"
        const val REFUSAL: String = "refusal"
        const val WINDOWS: String = "windows"
        const val OPERATION: String = "operation"
        const val ACTIONS: String = "actions"
        const val CAUSE: String = "cause"
        const val TIMEOUT: String = "timeout"
        const val PIPELINE: String = "pipeline"
        const val CALL: String = "call"
        const val ORIGIN: String = "navigation"
        const val CLOSE_HANDLER: String = "close-handler"
        const val CONDITION: String = "condition"
        const val DESTINATION: String = "destination"
        const val DENIAL: String = "denial"
        const val ENTRIES: String = "entries"
        const val VIEW: String = "view"
        const val CHANGE: String = "change"
        const val PART: String = "part"
        val FAILURES: Set<ViewChange> = setOf(ViewChange.Failed, ViewChange.Refused)

        fun shownCause(cause: Throwable?): String {
            val failure = cause ?: return TIMEOUT
            return failure::class.simpleName.orEmpty()
        }

        fun labelOf(result: NavigationResult): String = when (result) {
            is NavigationResult.Navigated -> "navigated"
            is NavigationResult.Redirected -> "redirected"
            is NavigationResult.Denied -> "denied"
            is NavigationResult.Blocked -> "blocked"
            NavigationResult.NotFound -> "not-found"
            is NavigationResult.TimedOut -> "timed-out"
            is NavigationResult.Failed -> "failed"
            NavigationResult.Busy -> "busy"
            NavigationResult.NoHistory -> "no-history"
            NavigationResult.Cancelled -> "cancelled"
        }
    }
}
