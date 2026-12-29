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

package com.davils.kiro.application.addon.navigation.stack.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.guard.LeaveGuard
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.EntryContext
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.stack.ResultKey
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.DisposableHandle

internal class EntryContextImpl<R : Route>(
    override val route: R,
    override val entry: Entry,
    override val pages: PageRouter,
    override val window: WindowHandle?,
) : EntryContext<R> {
    override fun title(text: String) {
        require(text.length <= Limits.MAX_TITLE_LENGTH) {
            "The title is longer than ${Limits.MAX_TITLE_LENGTH} characters"
        }
        title(Message.of(text))
    }

    override fun title(message: Message) {
        entry.state.title.value = message
    }

    override fun leaveGuard(guard: LeaveGuard): DisposableHandle = leaveGuard(guard = guard, isAskedWhenCovered = false)

    override fun leaveGuard(guard: LeaveGuard, isAskedWhenCovered: Boolean): DisposableHandle {
        entry.state.addLeaveGuard(guard = guard, isAskedWhenCovered = isAskedWhenCovered)
        return DisposableHandle { entry.state.removeLeaveGuard(guard) }
    }

    override fun <T : Any> setResult(key: ResultKey<T>, value: T) {
        entry.state.setResult(key = key, value = value)
    }

    override fun onClose(handler: suspend (reason: LeaveReason) -> Unit) {
        entry.state.addCloser(handler)
    }

    override fun toString(): String = "EntryContext(${entry.destination.id})"
}
