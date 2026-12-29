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
package com.davils.kiro.application.core.controller

/**
 * Where a [Controller] is in its one life, which only moves forward.
 *
 * @since 1.0.0
 */
public enum class ControllerLifecycle {
    /**
     * It exists, but nothing it does may run yet.
     *
     * @since 1.0.0
     */
    Created,

    /**
     * Its `onStart` runs.
     *
     * @since 1.0.0
     */
    Starting,

    /**
     * Its `onStart` ended and it works.
     *
     * @since 1.0.0
     */
    Started,

    /**
     * Its `onStart` failed. The failure was reported, and what the controller launched goes on until it is stopped.
     *
     * @since 1.0.0
     */
    Failed,

    /**
     * Its `onStop` ended and everything it launched was cancelled. It never starts again.
     *
     * @since 1.0.0
     */
    Stopped,
}
