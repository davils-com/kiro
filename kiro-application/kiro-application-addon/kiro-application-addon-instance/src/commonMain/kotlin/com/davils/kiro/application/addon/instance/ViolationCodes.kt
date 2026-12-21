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

import com.davils.kore.core.validation.violation.ViolationCode

/**
 * The codes of the violations by which the addon [Instance] refuses a description or the settings of an
 * administrator.
 *
 * @since 1.0.0
 */
public object ViolationCodes {
    /**
     * A scheme is no scheme of RFC 3986 in lower case of at most [Limits.MAX_SCHEME_LENGTH] characters.
     *
     * @since 1.0.0
     */
    public val INVALID_SCHEME: ViolationCode = ViolationCode("kiro.application.instance.invalid-scheme")

    /**
     * More than [Limits.MAX_SCHEMES] schemes.
     *
     * @since 1.0.0
     */
    public val TOO_MANY_SCHEMES: ViolationCode = ViolationCode("kiro.application.instance.too-many-schemes")

    /**
     * The name of a flag or an option does not start with two dashes followed by lower-case letters, digits and single
     * dashes, or is longer than [Limits.MAX_ARGUMENT_NAME_LENGTH].
     *
     * @since 1.0.0
     */
    public val INVALID_ARGUMENT: ViolationCode = ViolationCode("kiro.application.instance.invalid-argument")

    /**
     * A flag or an option is declared twice.
     *
     * @since 1.0.0
     */
    public val DUPLICATE_ARGUMENT: ViolationCode = ViolationCode("kiro.application.instance.duplicate-argument")

    /**
     * [Limits.AUTOSTART_ARGUMENT] is declared.
     *
     * @since 1.0.0
     */
    public val RESERVED_ARGUMENT: ViolationCode = ViolationCode("kiro.application.instance.reserved-argument")

    /**
     * More than [Limits.MAX_DECLARED_ARGUMENTS] flags and options.
     *
     * @since 1.0.0
     */
    public val TOO_MANY_ARGUMENTS: ViolationCode = ViolationCode("kiro.application.instance.too-many-arguments")

    /**
     * `handoffTimeout` lies outside of [Limits.MIN_HANDOFF_TIMEOUT] to [Limits.MAX_HANDOFF_TIMEOUT].
     *
     * @since 1.0.0
     */
    public val INVALID_HANDOFF_TIMEOUT: ViolationCode =
        ViolationCode("kiro.application.instance.invalid-handoff-timeout")

    /**
     * The settings name a limit that is not stricter than or equal to the one of [Limits], or not positive.
     *
     * @since 1.0.0
     */
    public val INVALID_LIMIT: ViolationCode = ViolationCode("kiro.application.instance.invalid-limit")
}
