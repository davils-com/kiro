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

package com.davils.kiro.application.addon.system

import kotlin.time.Duration

/**
 * Work that an addon does before the system sleeps, contributed through [SuspendTasks]. The tasks run at once and
 * each within its budget and the deadline of the system, whichever ends first; one that overruns is cancelled, and
 * the sleep is let go when every task ended or the deadline passed. A task that does not follow its cancellation,
 * such as one that blocks its thread, is left behind and does not begin again before its earlier run ended. Work that
 * blocks belongs on a dispatcher for it, so that it takes no thread the others need.
 *
 * Immutable and thread-safe.
 *
 * @property name the name of the task, a code like an [InhibitReason], unique among the tasks.
 * @property budget how long the task may take, from more than zero to [Limits.MAX_SUSPEND_BUDGET].
 * @property action the work; what it throws is contained and logged without its message.
 * @constructor Describes the task.
 * @throws IllegalArgumentException if the name is no code or the budget lies outside its bounds.
 * @since 1.0.0
 */
public class SuspendTask(
    public val name: String,
    public val budget: Duration,
    public val action: suspend () -> Unit,
) {
    init {
        require(InhibitReason.isValid(name)) { "The name of a suspend task must be a code" }
        val isBounded = budget.isPositive() && budget <= Limits.MAX_SUSPEND_BUDGET
        require(isBounded) { "The budget of a suspend task breaks its bounds" }
    }

    override fun toString(): String = "SuspendTask($name, budget=$budget)"
}
