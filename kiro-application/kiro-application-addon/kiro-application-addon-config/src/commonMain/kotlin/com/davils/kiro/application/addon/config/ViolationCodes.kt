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

package com.davils.kiro.application.addon.config

import com.davils.kore.core.validation.violation.ViolationCode

/**
 * The violation codes of the description of the addon [Config]. Their values never change once released.
 *
 * @since 1.0.0
 */
public object ViolationCodes {
    /**
     * The prefix of the environment variables of a configuration is not upper snake case.
     *
     * @since 1.0.0
     */
    public val INVALID_PREFIX: ViolationCode = ViolationCode("kiro.application.config.invalid-prefix")

    /**
     * A configuration with secrets does not refuse secrets in plain text.
     *
     * @since 1.0.0
     */
    public val PLAINTEXT_SECRETS: ViolationCode = ViolationCode("kiro.application.config.plaintext-secrets")

    /**
     * A former id of a configuration is no id, is its id now or is named twice.
     *
     * @since 1.0.0
     */
    public val INVALID_FORMER_ID: ViolationCode = ViolationCode("kiro.application.config.invalid-former-id")

    /**
     * The code of a folder of items whose name is no lower-case kebab name.
     *
     * @since 1.0.0
     */
    public val INVALID_DIRECTORY: ViolationCode = ViolationCode("kiro.application.config.invalid-directory")

    /**
     * The name of a profile is no lower-case kebab name or is declared twice.
     *
     * @since 1.0.0
     */
    public val INVALID_PROFILE: ViolationCode = ViolationCode("kiro.application.config.invalid-profile")

    /**
     * An active profile is not declared.
     *
     * @since 1.0.0
     */
    public val UNKNOWN_PROFILE: ViolationCode = ViolationCode("kiro.application.config.unknown-profile")

    /**
     * Two configurations have the same id, or a part of Kiro is made configurable twice.
     *
     * @since 1.0.0
     */
    public val DUPLICATE: ViolationCode = ViolationCode("kiro.application.config.duplicate")

    /**
     * There are more values than the limits allow.
     *
     * @since 1.0.0
     */
    public val TOO_MANY: ViolationCode = ViolationCode("kiro.application.config.too-many")

    /**
     * The number or the age of the crash reports that are kept is not possible.
     *
     * @since 1.0.0
     */
    public val INVALID_RETENTION: ViolationCode = ViolationCode("kiro.application.config.invalid-retention")
}
