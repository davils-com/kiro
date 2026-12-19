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

package com.davils.kiro.application.addon.desktop

import com.davils.kore.core.validation.violation.ViolationCode

/**
 * The violation codes of the description of the addon [Desktop]. Their values never change once released.
 *
 * @since 1.0.0
 */
public object ViolationCodes {
    /**
     * A text is blank, has several lines or is longer than [Limits.MAX_TEXT_LENGTH] characters.
     *
     * @since 1.0.0
     */
    public val INVALID_TEXT: ViolationCode = ViolationCode("kiro.application.desktop.invalid-text")

    /**
     * The splash screen asks for a shortest time that is negative or longer than [Limits.MAX_MINIMUM_DURATION].
     *
     * @since 1.0.0
     */
    public val INVALID_DURATION: ViolationCode = ViolationCode("kiro.application.desktop.invalid-duration")

    /**
     * Two steps of the splash screen name the same addon.
     *
     * @since 1.0.0
     */
    public val DUPLICATE_STEP: ViolationCode = ViolationCode("kiro.application.desktop.duplicate-step")

    /**
     * The splash screen has more than [Limits.MAX_STEPS] steps.
     *
     * @since 1.0.0
     */
    public val TOO_MANY_STEPS: ViolationCode = ViolationCode("kiro.application.desktop.too-many-steps")

    /**
     * The tray has no icon.
     *
     * @since 1.0.0
     */
    public val MISSING_ICON: ViolationCode = ViolationCode("kiro.application.desktop.missing-icon")

    /**
     * The id of the application for its notifications has a character the systems do not take, or is too long.
     *
     * @since 1.0.0
     */
    public val INVALID_APPLICATION_ID: ViolationCode = ViolationCode("kiro.application.desktop.invalid-application-id")

    /**
     * The application asks for no notification or more than [Limits.MAX_PER_MINUTE] within a minute.
     *
     * @since 1.0.0
     */
    public val INVALID_RATE: ViolationCode = ViolationCode("kiro.application.desktop.invalid-rate")

    /**
     * A notification has more than [Limits.MAX_ACTIONS] actions.
     *
     * @since 1.0.0
     */
    public val TOO_MANY_ACTIONS: ViolationCode = ViolationCode("kiro.application.desktop.too-many-actions")

    /**
     * Two actions of a notification have the same id.
     *
     * @since 1.0.0
     */
    public val DUPLICATE_ACTION: ViolationCode = ViolationCode("kiro.application.desktop.duplicate-action")
}
