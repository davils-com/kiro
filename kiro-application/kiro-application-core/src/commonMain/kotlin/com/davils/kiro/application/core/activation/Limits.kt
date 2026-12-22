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

package com.davils.kiro.application.core.activation

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * The bounds of an [Activation] and of the activations an application holds until they are handled.
 *
 * An activation can come from another process, so everything in it is bounded before it is read.
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * The most arguments an activation, and the start of an application, carries.
     *
     * @since 1.0.0
     */
    public const val MAX_ARGUMENTS: Int = 256

    /**
     * The most characters of one argument.
     *
     * @since 1.0.0
     */
    public const val MAX_ARGUMENT_LENGTH: Int = 8_192

    /**
     * The most files an activation carries.
     *
     * @since 1.0.0
     */
    public const val MAX_FILES: Int = 64

    /**
     * The most links an activation carries.
     *
     * @since 1.0.0
     */
    public const val MAX_LINKS: Int = 16

    /**
     * The most characters of one link.
     *
     * @since 1.0.0
     */
    public const val MAX_LINK_LENGTH: Int = 8_192

    /**
     * The most characters of the activation token of a desktop.
     *
     * @since 1.0.0
     */
    public const val MAX_TOKEN_LENGTH: Int = 512

    /**
     * The most activations an application holds while no handler takes them yet; a further one is refused.
     *
     * @since 1.0.0
     */
    public const val MAX_PENDING: Int = 16

    /**
     * How long one handler may take for one activation; a longer one is ended and reported to the failure handler, so
     * that it holds up neither the other handlers nor the next activation. A handler moves longer work to a scope of
     * its own.
     *
     * @since 1.0.0
     */
    public val HANDLER_TIMEOUT: Duration = 5.seconds

    internal fun isBounded(arguments: List<String>): Boolean =
        arguments.size <= MAX_ARGUMENTS && arguments.all { argument -> argument.length <= MAX_ARGUMENT_LENGTH }
}
