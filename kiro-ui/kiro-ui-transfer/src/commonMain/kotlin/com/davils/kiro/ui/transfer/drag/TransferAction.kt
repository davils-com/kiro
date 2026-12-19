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

package com.davils.kiro.ui.transfer.drag

/**
 * What becomes of a content that is dragged from one place to another.
 *
 * @since 1.0.0
 */
public enum class TransferAction {
    /**
     * The target gets a copy and the source keeps its own.
     *
     * @since 1.0.0
     */
    Copy,

    /**
     * The target gets the content and the source removes it.
     *
     * @since 1.0.0
     */
    Move,

    /**
     * The target refers to the content, which stays where it is.
     *
     * @since 1.0.0
     */
    Link,
}
