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

import com.davils.kore.core.validation.violation.ViolationCode

/**
 * The violation codes of the description of the addon [Shortcuts]. Their values never change once released.
 *
 * @since 1.0.0
 */
public object ViolationCodes {
    /**
     * The id of an action or a context is no dotted name in lower case of at most [Limits.MAX_ID_LENGTH] characters.
     *
     * @since 1.0.0
     */
    public val INVALID_ID: ViolationCode = ViolationCode("kiro.application.shortcut.invalid-id")

    /**
     * A title is blank or longer than [Limits.MAX_TITLE_LENGTH].
     *
     * @since 1.0.0
     */
    public val INVALID_TITLE: ViolationCode = ViolationCode("kiro.application.shortcut.invalid-title")

    /**
     * A binding uses an unknown key, types text where that is not possible, or takes a key that moves the focus.
     *
     * @since 1.0.0
     */
    public val INVALID_BINDING: ViolationCode = ViolationCode("kiro.application.shortcut.invalid-binding")

    /**
     * A role is empty, too long or holds whitespace.
     *
     * @since 1.0.0
     */
    public val INVALID_ROLE: ViolationCode = ViolationCode("kiro.application.shortcut.invalid-role")

    /**
     * Options of an action exclude each other, such as an action of a context that runs before the focused element.
     *
     * @since 1.0.0
     */
    public val INVALID_OPTION: ViolationCode = ViolationCode("kiro.application.shortcut.invalid-option")

    /**
     * Two actions have the same id.
     *
     * @since 1.0.0
     */
    public val DUPLICATE_ACTION: ViolationCode = ViolationCode("kiro.application.shortcut.duplicate-action")

    /**
     * Two actions of the same context have the same default binding on a platform, or one begins the other.
     *
     * @since 1.0.0
     */
    public val CONFLICT: ViolationCode = ViolationCode("kiro.application.shortcut.conflict")

    /**
     * A handler belongs to an action that is not described, to an action of a context, or is the second of its action.
     *
     * @since 1.0.0
     */
    public val INVALID_HANDLER: ViolationCode = ViolationCode("kiro.application.shortcut.invalid-handler")

    /**
     * The time a key sequence waits is negative or longer than [Limits.MAX_SEQUENCE_TIMEOUT].
     *
     * @since 1.0.0
     */
    public val INVALID_TIMEOUT: ViolationCode = ViolationCode("kiro.application.shortcut.invalid-timeout")

    /**
     * There are more values than the limits allow.
     *
     * @since 1.0.0
     */
    public val TOO_MANY: ViolationCode = ViolationCode("kiro.application.shortcut.too-many")
}
