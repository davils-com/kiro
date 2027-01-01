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

package com.davils.kiro.application.addon.config.fault

/**
 * A configuration that runs without all of its texts, for an application that tells the user about it.
 *
 * Immutable and thread-safe.
 *
 * @property configuration the id of the definition.
 * @property reason why.
 * @since 1.0.0
 */
public class ConfigFault internal constructor(public val configuration: String, public val reason: ConfigFaultReason) {
    /**
     * Compares the configuration and the reason.
     *
     * @param other the object to compare with.
     * @return whether [other] is the same fault.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean =
        other is ConfigFault && other.configuration == configuration && other.reason == reason

    /**
     * Hashes the configuration and the reason.
     *
     * @return the hash code.
     * @since 1.0.0
     */
    override fun hashCode(): Int = listOf(configuration, reason).hashCode()

    /**
     * Shows the configuration and the reason.
     *
     * @return the fault as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ConfigFault($configuration, $reason)"
}
