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

package com.davils.kiro.application.core.stage

import com.davils.kore.core.annotation.DavilsInternal

/**
 * Tells an addon of Kiro why it stops, which the shutdown of the host alone does not say. It is the instance of the
 * addon `com.davils.kiro.application`.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface ApplicationStage {
    /**
     * Whether the application still starts. An addon that stops meanwhile is rolled back, because a later one failed or
     * concluded the start, and not unloaded: what the logging of the application needs stays until
     * [com.davils.kiro.application.core.Application.stop].
     *
     * @since 1.0.0
     */
    public val isStarting: Boolean

    /**
     * The names other modules of Kiro share with the application.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The id of the addon that is the application.
         *
         * @since 1.0.0
         */
        public const val ADDON: String = "com.davils.kiro.application"

        /**
         * The task that closes the files of the application, after its logging. The logging waits for every flushing
         * task but this one and [INSTANCE].
         *
         * @since 1.0.0
         */
        public const val FILES: String = "com.davils.kiro.filesystem.close"

        /**
         * The task that gives the place of the running instance back, after the files of the application.
         *
         * @since 1.0.0
         */
        public const val INSTANCE: String = "com.davils.kiro.instance.release"
    }
}
