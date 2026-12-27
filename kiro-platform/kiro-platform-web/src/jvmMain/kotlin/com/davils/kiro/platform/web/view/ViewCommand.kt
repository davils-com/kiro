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

package com.davils.kiro.platform.web.view

import com.davils.kore.core.annotation.DavilsInternal

/**
 * What the menu for editing of an application does with a page.
 *
 * @since 1.0.0
 */
@DavilsInternal
public enum class ViewCommand {
    /**
     * Copies what is selected.
     *
     * @since 1.0.0
     */
    Copy,

    /**
     * Copies what is selected and takes it out.
     *
     * @since 1.0.0
     */
    Cut,

    /**
     * Writes what was copied.
     *
     * @since 1.0.0
     */
    Paste,

    /**
     * Selects everything.
     *
     * @since 1.0.0
     */
    SelectAll,

    /**
     * Takes the last change back.
     *
     * @since 1.0.0
     */
    Undo,

    /**
     * Makes the change again that was taken back last.
     *
     * @since 1.0.0
     */
    Redo,
}
