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

package com.davils.kiro.application.addon.instance

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import com.davils.kiro.application.core.activation.Limits as ActivationLimits

/**
 * The bounds of the addon [Instance]. Everything that a later start hands over comes from another process and is
 * checked against them before it is read; the policy of an administrator may only make them stricter.
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * The version of the protocol between a later start and the running instance.
     *
     * @since 1.0.0
     */
    public const val PROTOCOL: Int = 1

    /**
     * The most bytes of one message between the processes.
     *
     * @since 1.0.0
     */
    public const val MAX_FRAME_BYTES: Int = 65_536

    /**
     * The fewest bytes the policy may allow for one message.
     *
     * @since 1.0.0
     */
    public const val MIN_FRAME_BYTES: Int = 1_024

    /**
     * The most arguments one handoff carries.
     *
     * @since 1.0.0
     */
    public const val MAX_ARGUMENTS: Int = ActivationLimits.MAX_ARGUMENTS

    /**
     * The most characters of one argument, file or link.
     *
     * @since 1.0.0
     */
    public const val MAX_TEXT_LENGTH: Int = ActivationLimits.MAX_ARGUMENT_LENGTH

    /**
     * The most files one handoff carries.
     *
     * @since 1.0.0
     */
    public const val MAX_FILES: Int = ActivationLimits.MAX_FILES

    /**
     * The most links one handoff carries.
     *
     * @since 1.0.0
     */
    public const val MAX_LINKS: Int = ActivationLimits.MAX_LINKS

    /**
     * The most characters of the activation token of a desktop.
     *
     * @since 1.0.0
     */
    public const val MAX_TOKEN_LENGTH: Int = ActivationLimits.MAX_TOKEN_LENGTH

    /**
     * The most characters of the version a later start names.
     *
     * @since 1.0.0
     */
    public const val MAX_VERSION_LENGTH: Int = 64

    /**
     * The most connections the running instance serves at once.
     *
     * @since 1.0.0
     */
    public const val MAX_CONNECTIONS: Int = 4

    /**
     * The most handoffs the running instance takes within a second.
     *
     * @since 1.0.0
     */
    public const val MAX_FORWARDS_PER_SECOND: Int = 10

    /**
     * The most schemes of links an application may allow.
     *
     * @since 1.0.0
     */
    public const val MAX_SCHEMES: Int = 16

    /**
     * The most characters of a scheme.
     *
     * @since 1.0.0
     */
    public const val MAX_SCHEME_LENGTH: Int = 32

    /**
     * The most flags and options an application may declare together.
     *
     * @since 1.0.0
     */
    public const val MAX_DECLARED_ARGUMENTS: Int = 64

    /**
     * The most characters of the name of a flag or an option, such as `--profile`.
     *
     * @since 1.0.0
     */
    public const val MAX_ARGUMENT_NAME_LENGTH: Int = 64

    /**
     * The argument with which the autostart of the user starts an application, which makes the activation of its start
     * one of `Autostart`; it may not be declared. The login item of a signed bundle on macOS 13 or later cannot carry
     * it, so that start is one of `Launch`.
     *
     * @since 1.0.0
     */
    public const val AUTOSTART_ARGUMENT: String = "--kiro-autostart"

    /**
     * How long the running instance waits for the next message of a connection before it closes it.
     *
     * @since 1.0.0
     */
    public val READ_DEADLINE: Duration = 5.seconds

    /**
     * The shortest `handoffTimeout`.
     *
     * @since 1.0.0
     */
    public val MIN_HANDOFF_TIMEOUT: Duration = 1.seconds

    /**
     * The longest `handoffTimeout`, well below the start timeout of an addon in Kaddon.
     *
     * @since 1.0.0
     */
    public val MAX_HANDOFF_TIMEOUT: Duration = 20.seconds

    /**
     * How long a later start tries to reach the running instance unless the application says otherwise.
     *
     * @since 1.0.0
     */
    public val DEFAULT_HANDOFF_TIMEOUT: Duration = 10.seconds
}
