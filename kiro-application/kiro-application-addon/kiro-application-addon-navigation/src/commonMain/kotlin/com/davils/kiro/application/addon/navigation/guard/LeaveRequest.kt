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

import com.davils.kiro.application.addon.navigation.stack.Entry

/**
 * A request to close [entry], as a [LeaveGuard] and the [LeaveConfirmation] see it.
 *
 * Immutable. Its `toString` shows the id of the destination of the entry and the reason, never the route.
 *
 * @property entry the entry that would be closed.
 * @property reason why it would be closed.
 * @since 1.0.0
 */
public class LeaveRequest internal constructor(public val entry: Entry, public val reason: LeaveReason) {
    /**
     * Shows the id of the destination of the entry and the reason.
     *
     * @return the request as text.
     * @since 1.0.0
     */
    override fun toString(): String = "LeaveRequest(${entry.destination.id}, $reason)"
}
