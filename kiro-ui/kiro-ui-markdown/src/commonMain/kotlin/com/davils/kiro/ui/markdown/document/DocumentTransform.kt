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
 * Changes a document after it was read and before it is shown, such as to number its headings.
 *
 * It is called again whenever the text grows, so it takes time in proportion to the document. An exception leaves the
 * document as it was.
 *
 * @since 1.0.0
 */
public fun interface DocumentTransform {
    /**
     * Changes a document.
     *
     * @param document the document as it was read.
     * @return the document to show.
     * @since 1.0.0
     */
    public fun transform(document: MarkdownDocument): MarkdownDocument
}
