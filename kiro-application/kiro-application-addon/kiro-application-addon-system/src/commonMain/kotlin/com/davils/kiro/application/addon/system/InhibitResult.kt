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

/**
 * What [SystemSession.inhibit] answered.
 *
 * @since 1.0.0
 */
public sealed interface InhibitResult {
    /**
     * The inhibitor is held.
     *
     * @property handle what ends it.
     * @constructor Holds the handle, such as for a test double of [SystemSession].
     * @since 1.0.0
     */
    public class Granted(public val handle: InhibitionHandle) : InhibitResult {
        override fun toString(): String = "Granted(${handle.kind})"
    }

    /**
     * The inhibitor was refused.
     *
     * @property refusal why.
     * @constructor Holds the refusal, such as for a test double of [SystemSession].
     * @since 1.0.0
     */
    public class Refused(public val refusal: InhibitRefusal) : InhibitResult {
        override fun equals(other: Any?): Boolean = other is Refused && other.refusal == refusal

        override fun hashCode(): Int = refusal.hashCode()

        override fun toString(): String = "Refused($refusal)"
    }
}
