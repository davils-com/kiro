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

package com.davils.kiro.platform.web.page

import com.davils.kiro.platform.web.address.WebOrigin

/**
 * Something a page asks through `alert`, `confirm` or `prompt`.
 *
 * Its words come from the page. Show them with [origin], so nobody takes them for a question of the application. A page
 * can ask without end, so offer [silence] when it [isRepeated].
 *
 * @property kind what the page wants to know.
 * @property origin who asks, or `null` for a page without an origin, such as a text the application shows.
 * @property text what the page says.
 * @property suggestion the answer the page suggests for [WebDialogKind.Input].
 * @property isRepeated whether the same page asked before. A page that loads itself again, or another page of its
 *   origin, is still the same one until the application loads a page.
 * @param onSilence hears that the page may ask nothing more.
 * @param onAnswer hears the answer, or `null` for a refusal.
 * @since 1.0.0
 */
public class WebDialog(
    public val kind: WebDialogKind,
    public val origin: WebOrigin?,
    public val text: String,
    public val suggestion: String,
    public val isRepeated: Boolean = false,
    private val onSilence: () -> Unit = {},
    private val onAnswer: (String?) -> Unit,
) {
    /**
     * Agrees. Only the first answer counts.
     *
     * @param text the answer to [WebDialogKind.Input], which the other kinds do not hear.
     * @since 1.0.0
     */
    public fun accept(text: String = suggestion) {
        onAnswer(text)
    }

    /**
     * Refuses. Only the first answer counts.
     *
     * @since 1.0.0
     */
    public fun dismiss() {
        onAnswer(null)
    }

    /**
     * Refuses, and refuses whatever the page and the others of its origin ask from now on, until the application loads
     * a page.
     *
     * @since 1.0.0
     */
    public fun silence() {
        onSilence()
        dismiss()
    }

    override fun toString(): String = "WebDialog(kind=$kind, origin=${origin ?: "none"})"
}
