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

package com.davils.kiro.application.addon.autostart

/**
 * What became of [AutostartControl.enable] or [AutostartControl.disable]; a refusal is a value, never an exception.
 *
 * @since 1.0.0
 */
public sealed interface AutostartResult {
    /**
     * The wish was kept and the entry follows it as far as the system lets it; [AutostartControl.state] tells whether
     * the system still waits for the approval of the user or the user turned the entry off in the system.
     *
     * @since 1.0.0
     */
    public object Done : AutostartResult {
        override fun toString(): String = "Done"
    }

    /**
     * It was refused, and the wish in the settings is what it was before. An entry that points to another program is
     * removed all the same when it is found on the way, see [AutostartEvent.Tampered].
     *
     * @property refusal why.
     * @since 1.0.0
     */
    public class Refused internal constructor(public val refusal: AutostartRefusal) : AutostartResult {
        override fun equals(other: Any?): Boolean = other is Refused && other.refusal == refusal

        override fun hashCode(): Int = refusal.hashCode()

        override fun toString(): String = "Refused($refusal)"
    }
}
