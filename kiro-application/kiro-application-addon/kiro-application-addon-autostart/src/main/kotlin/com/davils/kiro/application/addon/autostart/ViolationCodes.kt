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

import com.davils.kore.core.validation.violation.ViolationCode

/**
 * The codes of the violations by which the addon [Autostart] refuses a description.
 *
 * @since 1.0.0
 */
public object ViolationCodes {
    /**
     * The `launcher` is empty, longer than [Limits.MAX_LAUNCHER], not absolute, not normalized or holds a control
     * character.
     *
     * @since 1.0.0
     */
    public val INVALID_LAUNCHER: ViolationCode = ViolationCode("kiro.application.autostart.invalid-launcher")

    /**
     * The `appId` is empty, longer than [Limits.MAX_APP_ID] or holds a character other than letters, digits, dots,
     * hyphens and underscores, or does not begin with a letter or a digit.
     *
     * @since 1.0.0
     */
    public val INVALID_APP_ID: ViolationCode = ViolationCode("kiro.application.autostart.invalid-app-id")

    /**
     * The `name` is blank, longer than [Limits.MAX_NAME] or holds a control character.
     *
     * @since 1.0.0
     */
    public val INVALID_NAME: ViolationCode = ViolationCode("kiro.application.autostart.invalid-name")

    /**
     * The `reason` is blank, longer than [Limits.MAX_REASON] or holds a control character.
     *
     * @since 1.0.0
     */
    public val INVALID_REASON: ViolationCode = ViolationCode("kiro.application.autostart.invalid-reason")
}
