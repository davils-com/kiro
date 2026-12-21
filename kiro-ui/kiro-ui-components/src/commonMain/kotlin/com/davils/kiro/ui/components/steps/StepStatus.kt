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

/**
 * Where a step of [Steps] stands in the progress.
 *
 * @since 1.0.0
 */
public enum class StepStatus {
    /**
     * The step is done: it lies before the current step.
     *
     * @since 1.0.0
     */
    Completed,

    /**
     * The step is the one being worked on.
     *
     * @since 1.0.0
     */
    Current,

    /**
     * The step was not reached yet: it lies after the current step.
     *
     * @since 1.0.0
     */
    Upcoming,
}
