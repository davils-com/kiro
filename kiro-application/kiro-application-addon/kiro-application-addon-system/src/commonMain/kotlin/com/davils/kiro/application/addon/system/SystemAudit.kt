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

import com.davils.kaddon.core.addon.AddonId
import com.davils.konfetti.core.Event
import com.davils.konfetti.core.TopicKey
import kotlin.time.Duration

/**
 * The audit of the addon [System], published on [TOPIC] and logged with the same codes and counts: every inhibitor
 * that was granted, ended or refused and every sleep whose tasks overran its deadline. It names the addon that held an
 * inhibitor, its kind, its duration and its reason code, never a free text or another value.
 *
 * @since 1.0.0
 */
public sealed class SystemAudit : Event {
    internal abstract val parts: List<Any>

    override fun equals(other: Any?): Boolean =
        other is SystemAudit && other::class == this::class && other.parts == parts

    override fun hashCode(): Int = parts.hashCode()

    override fun toString(): String = "${this::class.simpleName.orEmpty()}(${parts.joinToString()})"

    /**
     * An inhibitor was granted.
     *
     * @property holder the addon that holds it.
     * @property inhibition what it holds off.
     * @property reason why.
     * @property timeout when it ends at the latest.
     * @since 1.0.0
     */
    public class InhibitionGranted internal constructor(
        public val holder: AddonId,
        public val inhibition: Inhibition,
        public val reason: InhibitReason,
        public val timeout: Duration,
    ) : SystemAudit() {
        override val parts: List<Any> get() = listOf(holder, inhibition, reason, timeout)
    }

    /**
     * An inhibitor ended.
     *
     * @property holder the addon that held it.
     * @property inhibition what it held off.
     * @property reason why it was held.
     * @property heldFor how long it was held.
     * @property ending why it ended.
     * @since 1.0.0
     */
    public class InhibitionEnded internal constructor(
        public val holder: AddonId,
        public val inhibition: Inhibition,
        public val reason: InhibitReason,
        public val heldFor: Duration,
        public val ending: InhibitionEnding,
    ) : SystemAudit() {
        override val parts: List<Any> get() = listOf(holder, inhibition, reason, heldFor, ending)
    }

    /**
     * An inhibitor was refused.
     *
     * @property holder the addon that asked for it.
     * @property inhibition what it should have held off.
     * @property reason why it was asked for.
     * @property refusal why it was refused.
     * @since 1.0.0
     */
    public class InhibitionRefused internal constructor(
        public val holder: AddonId,
        public val inhibition: Inhibition,
        public val reason: InhibitReason,
        public val refusal: InhibitRefusal,
    ) : SystemAudit() {
        override val parts: List<Any> get() = listOf(holder, inhibition, reason, refusal)
    }

    /**
     * Tasks before a sleep did not end before the deadline of the system or their own budget; they were cancelled and
     * the sleep was let go.
     *
     * @property overran how many tasks were cancelled.
     * @property total how many tasks ran.
     * @since 1.0.0
     */
    public class SuspendTasksOverran internal constructor(public val overran: Int, public val total: Int) :
        SystemAudit() {
        override val parts: List<Any> get() = listOf(overran, total)
    }

    /**
     * The topic of the audit.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The topic `kiro.system.audit`.
         *
         * @since 1.0.0
         */
        public val TOPIC: TopicKey<SystemAudit> = TopicKey("kiro.system.audit")
    }
}
