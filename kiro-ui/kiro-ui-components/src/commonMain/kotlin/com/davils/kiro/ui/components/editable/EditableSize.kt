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

package com.davils.kiro.ui.components.editable

/**
 * The size of an [Editable].
 *
 * The sizes are open: implement this interface for a size of your own and resolve it in your [EditableStyles].
 *
 * @since 1.0.0
 */
public interface EditableSize {
    /**
     * The size of a text of the usual size, as high as an input.
     *
     * @since 1.0.0
     */
    public data object Default : EditableSize

    /**
     * A smaller text, for dense lists and tables.
     *
     * @since 1.0.0
     */
    public data object Sm : EditableSize

    /**
     * A larger text, for the title of a page or a card.
     *
     * @since 1.0.0
     */
    public data object Lg : EditableSize
}
