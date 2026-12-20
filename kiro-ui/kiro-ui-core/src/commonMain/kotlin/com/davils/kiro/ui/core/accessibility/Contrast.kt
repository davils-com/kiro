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

package com.davils.kiro.ui.core.accessibility

/**
 * How strongly a theme sets its texts, borders and marks apart from what lies behind them.
 *
 * @since 1.0.0
 */
public enum class Contrast {
    /**
     * The contrast of the level AA of WCAG 2.2: at least 4.5 to 1 for texts and 3 to 1 for the marks of controls.
     *
     * @since 1.0.0
     */
    Standard,

    /**
     * The contrast of the level AAA for texts, at least 7 to 1, with solid borders in place of tints and shadows.
     *
     * @since 1.0.0
     */
    High,
}
