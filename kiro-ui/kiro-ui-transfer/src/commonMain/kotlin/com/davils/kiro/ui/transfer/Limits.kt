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

package com.davils.kiro.ui.transfer

/**
 * The hard limits of a transfer, in both directions. What breaks one is refused, never truncated.
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * The longest text and the longest HTML of a content, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_TEXT_LENGTH: Int = 16_777_216

    /**
     * The most links of a content.
     *
     * @since 1.0.0
     */
    public const val MAX_LINKS: Int = 1_024

    /**
     * The longest link, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_LINK_LENGTH: Int = 8_192

    /**
     * The most pixels of an image, its width times its height.
     *
     * @since 1.0.0
     */
    public const val MAX_IMAGE_PIXELS: Long = 67_108_864L

    /**
     * The most files of a content.
     *
     * @since 1.0.0
     */
    public const val MAX_FILES: Int = 10_000

    /**
     * The most objects of the application in a content.
     *
     * @since 1.0.0
     */
    public const val MAX_VALUES: Int = 16

    /**
     * The longest name of a [com.davils.kiro.ui.transfer.content.TransferKey], in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_KEY_LENGTH: Int = 256
}
