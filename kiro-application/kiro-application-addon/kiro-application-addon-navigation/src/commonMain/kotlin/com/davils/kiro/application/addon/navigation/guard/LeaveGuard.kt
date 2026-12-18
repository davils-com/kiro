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

/**
 * Decides whether an entry may be closed, such as an editor with unsaved changes. Registered on an entry with
 * `EntryContext.leaveGuard`, or implemented by the controller of the entry itself.
 *
 * A leave guard may ask the user through [LeaveConfirmation]. It runs contained under `Timeouts.leave`: an exception
 * fails the request with `Failed`, a timeout with `TimedOut`, and the entry stays open either way. Entries closed by
 * force, because their roles were revoked or their addon was withdrawn, are not asked.
 *
 * @since 1.0.0
 */
public fun interface LeaveGuard {
    /**
     * Decides about [request].
     *
     * @param request the entry and why it would be closed.
     * @return whether the entry may be closed.
     * @since 1.0.0
     */
    public suspend fun check(request: LeaveRequest): LeaveDecision
}
