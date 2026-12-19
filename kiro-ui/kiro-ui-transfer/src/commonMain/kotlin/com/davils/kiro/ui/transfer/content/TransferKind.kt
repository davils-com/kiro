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

package com.davils.kiro.ui.transfer.content

/**
 * A form in which a [TransferContent] carries its content.
 *
 * @since 1.0.0
 */
public enum class TransferKind {
    /**
     * Plain text.
     *
     * @since 1.0.0
     */
    Text,

    /**
     * Text with the markup of HTML.
     *
     * @since 1.0.0
     */
    Html,

    /**
     * Links, as absolute URIs.
     *
     * @since 1.0.0
     */
    Links,

    /**
     * An image.
     *
     * @since 1.0.0
     */
    Image,

    /**
     * Files.
     *
     * @since 1.0.0
     */
    Files,

    /**
     * Objects of the application itself, which never leave it.
     *
     * @since 1.0.0
     */
    Values,
}
