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

package com.davils.kiro.ui.markdown.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.davils.kiro.ui.markdown.document.MarkdownInline

/**
 * Gives the images of a document. Kiro loads nothing on its own, so that a document cannot reach the network or a file
 * unless the application lets it.
 *
 * @since 1.0.0
 */
public fun interface ImageSource {
    /**
     * Returns the image for a place in the document.
     *
     * @param image names the address and the description. Check the address before you load anything from it.
     * @return the image, which has to know its size, or `null` while it loads or if it is not shown. Its description
     *   stands in its place then.
     * @since 1.0.0
     */
    @Composable
    public fun imageOf(image: MarkdownInline.Image): Painter?

    /**
     * Holds the source without images.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Shows the description of every image in its place.
         *
         * @since 1.0.0
         */
        public val None: ImageSource = ImageSource { _ -> null }
    }
}
