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

package com.davils.kiro.ui.core.testing

private const val NAME_AND_ROLE: String = "4.1.2"

/**
 * A rule of WCAG 2.2 that [accessibilityFindingsOf] can check.
 *
 * @property criterion the number of the success criterion.
 * @since 1.0.0
 */
public enum class AccessibilityRule(public val criterion: String) {
    /**
     * A control says what it is for, through its text or a content description.
     *
     * @since 1.0.0
     */
    NamedControl(NAME_AND_ROLE),

    /**
     * What can be clicked says what kind of control it is.
     *
     * @since 1.0.0
     */
    KnownRole(NAME_AND_ROLE),

    /**
     * A field for a text has a label; the text in it and its placeholder are none.
     *
     * @since 1.0.0
     */
    LabelledField("3.3.2"),

    /**
     * A dialog says its title.
     *
     * @since 1.0.0
     */
    TitledDialog(NAME_AND_ROLE),

    /**
     * A target is at least 24 by 24 dp large, or far enough from every other target. One without a width or a height
     * is neither, for nobody can see or hit it.
     *
     * @since 1.0.0
     */
    LargeTarget("2.5.8"),

    /**
     * A text is not cut off at the scale it is shown with.
     *
     * @since 1.0.0
     */
    UncutText("1.4.4"),
}
