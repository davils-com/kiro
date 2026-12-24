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
 * A key that is held while something else happens.
 *
 * @since 1.0.0
 */
@DavilsInternal
public enum class ViewModifier {
    /**
     * The key for capital letters.
     *
     * @since 1.0.0
     */
    Shift,

    /**
     * The control key.
     *
     * @since 1.0.0
     */
    Control,

    /**
     * The key beside the space bar.
     *
     * @since 1.0.0
     */
    Alt,

    /**
     * The key of the system.
     *
     * @since 1.0.0
     */
    Meta,
}
