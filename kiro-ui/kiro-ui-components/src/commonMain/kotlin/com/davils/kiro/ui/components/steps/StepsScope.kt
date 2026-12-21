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

package com.davils.kiro.ui.components.steps

import androidx.compose.runtime.Composable

/**
 * The scope in which the content of [Steps] declares its steps.
 *
 * @since 1.0.0
 */
public interface StepsScope {
    /**
     * Adds a step after the steps added before it.
     *
     * @param title the title of the step.
     * @param description a second line below the title, or `null` for none.
     * @param enabled whether the step can be chosen, where steps can be chosen at all.
     * @param content the content shown while the step is the current one, or `null` for none.
     * @since 1.0.0
     */
    public fun step(
        title: String,
        description: String? = null,
        enabled: Boolean = true,
        content: (@Composable () -> Unit)? = null,
    )
}
