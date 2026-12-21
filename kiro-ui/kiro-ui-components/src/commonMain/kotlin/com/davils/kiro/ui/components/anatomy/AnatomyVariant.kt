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

package com.davils.kiro.ui.components.anatomy

/**
 * The variant of an [Anatomy], which decides how its lines run.
 *
 * The variants are open: implement this interface for a variant of your own and resolve it in your [AnatomyStyles].
 *
 * @since 1.0.0
 */
public interface AnatomyVariant {
    /**
     * A line runs in right angles from its part to its label.
     *
     * @since 1.0.0
     */
    public data object Elbow : AnatomyVariant

    /**
     * A line runs straight from its part to its label.
     *
     * @since 1.0.0
     */
    public data object Straight : AnatomyVariant
}
