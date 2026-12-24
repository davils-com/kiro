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
 * What a pointer does.
 *
 * @since 1.0.0
 */
@DavilsInternal
public enum class ViewGesture {
    /**
     * It moves over the page.
     *
     * @since 1.0.0
     */
    Move,

    /**
     * It presses a button.
     *
     * @since 1.0.0
     */
    Press,

    /**
     * It lets go of a button.
     *
     * @since 1.0.0
     */
    Release,

    /**
     * It comes onto the page.
     *
     * @since 1.0.0
     */
    Enter,

    /**
     * It leaves the page.
     *
     * @since 1.0.0
     */
    Leave,
}
