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

package com.davils.kiro.ui.code.console

/**
 * How important a message of a console is.
 *
 * @since 1.0.0
 */
public enum class ConsoleLevel {
    /**
     * A message that only tells what happened.
     *
     * @since 1.0.0
     */
    Log,

    /**
     * A warning about something that may be wrong.
     *
     * @since 1.0.0
     */
    Warn,

    /**
     * An error.
     *
     * @since 1.0.0
     */
    Error,
}
