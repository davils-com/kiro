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

package com.davils.kiro.application.addon.shortcut

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * The hard limits of the addon [Shortcuts]. What breaks one is refused, never truncated.
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * The longest id of an action or a context, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_ID_LENGTH: Int = 256

    /**
     * The longest title of an action or a context, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_TITLE_LENGTH: Int = 256

    /**
     * The most actions at the same time.
     *
     * @since 1.0.0
     */
    public const val MAX_ACTIONS: Int = 2_048

    /**
     * The most bindings of one action.
     *
     * @since 1.0.0
     */
    public const val MAX_BINDINGS: Int = 8

    /**
     * The most shortcuts of one key sequence.
     *
     * @since 1.0.0
     */
    public const val MAX_STROKES: Int = 3

    /**
     * The longest text of a binding, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_BINDING_LENGTH: Int = 128

    /**
     * The most roles an action may require.
     *
     * @since 1.0.0
     */
    public const val MAX_ROLES: Int = 32

    /**
     * The longest name of a role, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_ROLE_LENGTH: Int = 256

    /**
     * The longest time a key sequence may wait for its next shortcut.
     *
     * @since 1.0.0
     */
    public val MAX_SEQUENCE_TIMEOUT: Duration = 1.minutes
}
