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
 * An inhibitor that is held. It ends when it is closed, when its timeout passes, when the settings no longer allow its
 * kind, when the addon [System] stops and, by the system, when the process ends.
 *
 * Thread-safe; a second [close] does nothing.
 *
 * @since 1.0.0
 */
public interface InhibitionHandle : AutoCloseable {
    /**
     * What it holds off.
     *
     * @since 1.0.0
     */
    public val kind: Inhibition

    /**
     * Why it is held.
     *
     * @since 1.0.0
     */
    public val reason: InhibitReason

    /**
     * Whether it is still held.
     *
     * @since 1.0.0
     */
    public val isHeld: Boolean

    /**
     * Ends the inhibitor.
     *
     * @since 1.0.0
     */
    override fun close()
}
