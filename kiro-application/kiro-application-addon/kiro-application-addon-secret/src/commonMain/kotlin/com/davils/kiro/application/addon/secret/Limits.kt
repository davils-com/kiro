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
package com.davils.kiro.application.addon.secret

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * The limits of the addon [Secrets].
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * How many bytes a secret has at most; a text counts in UTF-8.
     *
     * @since 1.0.0
     */
    public const val MAX_SECRET_BYTES: Int = 65_536

    /**
     * How many secrets a vault holds at most.
     *
     * @since 1.0.0
     */
    public const val MAX_SECRETS: Int = 4_096

    /**
     * How many bytes the file of a vault has at most.
     *
     * @since 1.0.0
     */
    public const val MAX_VAULT_BYTES: Int = 16_777_216

    /**
     * The shortest passphrase [SecretsBuilder.minimumPassphrase] allows.
     *
     * @since 1.0.0
     */
    public const val SHORTEST_PASSPHRASE: Int = 12

    /**
     * The longest passphrase.
     *
     * @since 1.0.0
     */
    public const val LONGEST_PASSPHRASE: Int = 1_024

    /**
     * The shortest time [SecretsBuilder.lockAfter] allows.
     *
     * @since 1.0.0
     */
    public val MIN_LOCK_AFTER: Duration = 1.seconds

    /**
     * The longest time [SecretsBuilder.lockAfter] allows.
     *
     * @since 1.0.0
     */
    public val MAX_LOCK_AFTER: Duration = 1.days

    /**
     * How long the start waits for the keychain when the application sets nothing.
     *
     * @since 1.0.0
     */
    public val DEFAULT_OPEN_WITHIN: Duration = 20.seconds

    /**
     * The shortest time the start waits for the keychain.
     *
     * @since 1.0.0
     */
    public val MIN_OPEN_WITHIN: Duration = 100.milliseconds

    /**
     * The longest time the start waits for the keychain.
     *
     * @since 1.0.0
     */
    public val MAX_OPEN_WITHIN: Duration = 1.days

    /**
     * The time [SecretsBuilder.lockAfter] has by default.
     *
     * @since 1.0.0
     */
    public val DEFAULT_LOCK_AFTER: Duration = 15.minutes
}
