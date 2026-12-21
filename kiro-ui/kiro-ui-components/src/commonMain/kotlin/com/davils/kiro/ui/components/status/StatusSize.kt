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

package com.davils.kiro.ui.components.status

/**
 * The size of a [Status].
 *
 * The sizes are open: implement this interface for a size of your own and resolve it in your [StatusStyles].
 *
 * @since 1.0.0
 */
public interface StatusSize {
    /**
     * The size beside a text of the usual size.
     *
     * @since 1.0.0
     */
    public data object Default : StatusSize

    /**
     * A smaller dot, beside small texts.
     *
     * @since 1.0.0
     */
    public data object Sm : StatusSize

    /**
     * A larger dot, beside headings.
     *
     * @since 1.0.0
     */
    public data object Lg : StatusSize
}
