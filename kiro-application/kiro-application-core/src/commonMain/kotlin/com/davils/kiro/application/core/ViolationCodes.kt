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

package com.davils.kiro.application.core

import com.davils.kore.core.validation.violation.ViolationCode

/**
 * The stable codes of the violations an application description reports.
 *
 * @since 1.0.0
 */
public object ViolationCodes {
    /**
     * The name of the application is not a valid label.
     *
     * @since 1.0.0
     */
    public val INVALID_NAME: ViolationCode = ViolationCode("kiro.application.invalid-name")

    /**
     * The version of the application is not a semantic version.
     *
     * @since 1.0.0
     */
    public val INVALID_VERSION: ViolationCode = ViolationCode("kiro.application.invalid-version")

    /**
     * The application declares no identity.
     *
     * @since 1.0.0
     */
    public val MISSING_IDENTITY: ViolationCode = ViolationCode("kiro.application.missing-identity")

    /**
     * A timeout is not positive or longer than [Limits.MAX_TIMEOUT].
     *
     * @since 1.0.0
     */
    public val INVALID_TIMEOUT: ViolationCode = ViolationCode("kiro.application.invalid-timeout")

    /**
     * The application installs more than [Limits.MAX_PLUGINS] plugins.
     *
     * @since 1.0.0
     */
    public val TOO_MANY_PLUGINS: ViolationCode = ViolationCode("kiro.application.too-many-plugins")

    /**
     * A plugin is installed more than once.
     *
     * @since 1.0.0
     */
    public val DUPLICATE_PLUGIN: ViolationCode = ViolationCode("kiro.application.duplicate-plugin")

    /**
     * A plugin requires a plugin that is not installed.
     *
     * @since 1.0.0
     */
    public val MISSING_PLUGIN: ViolationCode = ViolationCode("kiro.application.missing-plugin")

    /**
     * Plugins require each other in a cycle.
     *
     * @since 1.0.0
     */
    public val PLUGIN_CYCLE: ViolationCode = ViolationCode("kiro.application.plugin-cycle")

    /**
     * The setup of a plugin failed or declares no start or more than one.
     *
     * @since 1.0.0
     */
    public val INVALID_SETUP: ViolationCode = ViolationCode("kiro.application.invalid-setup")

    /**
     * The plugins contribute more than [Limits.MAX_CONTRIBUTIONS_PER_KEY] values under one key.
     *
     * @since 1.0.0
     */
    public val TOO_MANY_CONTRIBUTIONS: ViolationCode = ViolationCode("kiro.application.too-many-contributions")
}
