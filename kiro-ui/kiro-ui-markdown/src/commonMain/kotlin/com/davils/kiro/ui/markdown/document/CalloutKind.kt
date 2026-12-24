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

package com.davils.kiro.ui.markdown.document

/**
 * What a callout tells its reader, as the first line of its quote names it, such as `[!NOTE]`.
 *
 * @since 1.0.0
 */
public enum class CalloutKind {
    /**
     * Something worth knowing.
     *
     * @since 1.0.0
     */
    Note,

    /**
     * Advice that helps.
     *
     * @since 1.0.0
     */
    Tip,

    /**
     * Something a reader needs to know.
     *
     * @since 1.0.0
     */
    Important,

    /**
     * Something that needs attention at once.
     *
     * @since 1.0.0
     */
    Warning,

    /**
     * Something that can go wrong.
     *
     * @since 1.0.0
     */
    Caution,
}
