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

package com.davils.kiro.ui.transfer.clipboard

/**
 * Why the clipboard did not do what it was asked.
 *
 * @since 1.0.0
 */
public enum class ClipboardFailure {
    /**
     * Another program holds the clipboard, or the one that owns its content does not answer. A later attempt may
     * succeed.
     *
     * @since 1.0.0
     */
    Busy,

    /**
     * The browser or the person refused the access, or the page does not have the focus.
     *
     * @since 1.0.0
     */
    Denied,

    /**
     * The platform cannot take any form of the content, such as files in a browser.
     *
     * @since 1.0.0
     */
    Unsupported,

    /**
     * The content of the clipboard breaks one of the [com.davils.kiro.ui.transfer.Limits].
     *
     * @since 1.0.0
     */
    TooLarge,

    /**
     * There is no clipboard, or it did not hand over what it announced.
     *
     * @since 1.0.0
     */
    Unavailable,

    /**
     * The clipboard took the content of [hold] and could not be emptied afterwards, so the content may still be there.
     *
     * @since 1.0.0
     */
    Kept,
}
