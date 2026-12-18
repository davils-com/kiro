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

package com.davils.kiro.application.addon.navigation.guard

import kotlinx.coroutines.flow.StateFlow

/**
 * The headless question whether an entry may be closed: a [LeaveGuard] calls [ask], the user interface shows
 * [pending] and answers it with [confirm] or [cancel]. One confirmation serves a page router and the routers of its
 * sections; questions are asked one after another.
 *
 * Thread-safe. A pending question holds the queue of the router that asked it; the caller of that navigation can
 * cancel it, which withdraws the question.
 *
 * @since 1.0.0
 */
public interface LeaveConfirmation {
    /**
     * The question being asked, or `null` when none is.
     *
     * @since 1.0.0
     */
    public val pending: StateFlow<LeaveRequest?>

    /**
     * Asks [request] and suspends until it is answered.
     *
     * @param request the question.
     * @return [LeaveDecision.Leave] after [confirm], [LeaveDecision.Stay] after [cancel].
     * @since 1.0.0
     */
    public suspend fun ask(request: LeaveRequest): LeaveDecision

    /**
     * Answers the pending question with [LeaveDecision.Leave]; does nothing when no question is pending.
     *
     * @since 1.0.0
     */
    public fun confirm()

    /**
     * Answers the pending question with [LeaveDecision.Stay]; does nothing when no question is pending.
     *
     * @since 1.0.0
     */
    public fun cancel()
}
