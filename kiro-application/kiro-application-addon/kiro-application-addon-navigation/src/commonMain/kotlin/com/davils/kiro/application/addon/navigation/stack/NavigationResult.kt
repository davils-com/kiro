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

package com.davils.kiro.application.addon.navigation.stack

import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.route.Destination

/**
 * The result of a request to a [PageRouter]. Only [Navigated] and [Redirected] changed the stack; every other result
 * left it as it was. `toString` shows ids, stages and the class of a cause, never a route or the message of an
 * exception.
 *
 * @since 1.0.0
 */
public sealed interface NavigationResult {
    /**
     * Whether the request opened or reached an entry.
     *
     * @since 1.0.0
     */
    public val isSuccess: Boolean get() = false

    /**
     * The request opened or reached [entry], which is on top of the stack now.
     *
     * @property entry the entry on top.
     * @since 1.0.0
     */
    public class Navigated internal constructor(public val entry: Entry) : NavigationResult {
        override val isSuccess: Boolean get() = true

        /**
         * Shows the id of the destination of the entry.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Navigated(${entry.destination.id})"
    }

    /**
     * A guard redirected the request from [from], and [entry] was opened instead.
     *
     * @property entry the entry on top.
     * @property from the destination that was asked for first.
     * @since 1.0.0
     */
    public class Redirected internal constructor(
        public val entry: Entry,
        public val from: Destination<*, *>,
    ) : NavigationResult {
        override val isSuccess: Boolean get() = true

        /**
         * Shows the ids of both destinations.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Redirected(${from.id} -> ${entry.destination.id})"
    }

    /**
     * A guard, a role or a limit denied the request.
     *
     * @property denial why.
     * @since 1.0.0
     */
    public class Denied internal constructor(public val denial: Denial) : NavigationResult {
        /**
         * Compares the denial.
         *
         * @param other the object to compare with.
         * @return whether [other] is denied for the same reason.
         * @since 1.0.0
         */
        override fun equals(other: Any?): Boolean = other is Denied && other.denial == denial

        /**
         * Hashes the denial.
         *
         * @return the hash code.
         * @since 1.0.0
         */
        override fun hashCode(): Int = denial.hashCode()

        /**
         * Shows the code of the denial.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Denied(${denial.code})"
    }

    /**
     * A leave guard of [entry] kept it open.
     *
     * @property entry the entry that stays.
     * @since 1.0.0
     */
    public class Blocked internal constructor(public val entry: Entry) : NavigationResult {
        /**
         * Shows the id of the destination of the entry.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Blocked(${entry.destination.id})"
    }

    /**
     * No destination has the route, or no entry has the id.
     *
     * @since 1.0.0
     */
    public object NotFound : NavigationResult {
        /**
         * Names the result.
         *
         * @return `NotFound`.
         * @since 1.0.0
         */
        override fun toString(): String = "NotFound"
    }

    /**
     * A guard took longer than its timeout and failed closed.
     *
     * @property stage the step that timed out.
     * @since 1.0.0
     */
    public class TimedOut internal constructor(public val stage: NavigationStage) : NavigationResult {
        /**
         * Compares the stage.
         *
         * @param other the object to compare with.
         * @return whether [other] timed out in the same stage.
         * @since 1.0.0
         */
        override fun equals(other: Any?): Boolean = other is TimedOut && other.stage == stage

        /**
         * Hashes the stage.
         *
         * @return the hash code.
         * @since 1.0.0
         */
        override fun hashCode(): Int = stage.hashCode()

        /**
         * Shows the stage.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "TimedOut($stage)"
    }

    /**
     * Code of the application threw, and the request failed closed.
     *
     * @property stage the step that failed.
     * @property cause what it threw; its message is foreign text and never shown by `toString`.
     * @since 1.0.0
     */
    public class Failed internal constructor(
        public val stage: NavigationStage,
        public val cause: Throwable,
    ) : NavigationResult {
        /**
         * Shows the stage and the class of the cause.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Failed($stage, ${cause::class.simpleName.orEmpty()})"
    }

    /**
     * The queue of the router was full, or a guard of the router navigated the same router.
     *
     * @since 1.0.0
     */
    public object Busy : NavigationResult {
        /**
         * Names the result.
         *
         * @return `Busy`.
         * @since 1.0.0
         */
        override fun toString(): String = "Busy"
    }

    /**
     * There is nothing to go back or forward to.
     *
     * @since 1.0.0
     */
    public object NoHistory : NavigationResult {
        /**
         * Names the result.
         *
         * @return `NoHistory`.
         * @since 1.0.0
         */
        override fun toString(): String = "NoHistory"
    }

    /**
     * The request was withdrawn before it changed the stack, because the entries were revoked, withdrawn or closed
     * by force meanwhile.
     *
     * @since 1.0.0
     */
    public object Cancelled : NavigationResult {
        /**
         * Names the result.
         *
         * @return `Cancelled`.
         * @since 1.0.0
         */
        override fun toString(): String = "Cancelled"
    }
}
