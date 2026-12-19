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

package com.davils.kiro.application.gradle.translation

/**
 * The visibility of the generated messages.
 *
 * @since 1.0.0
 */
public enum class Visibility {
    /**
     * Everyone who depends on the module sees them.
     *
     * @since 1.0.0
     */
    Public,

    /**
     * Only the module itself sees them, such as those of a library.
     *
     * @since 1.0.0
     */
    Internal,
}
