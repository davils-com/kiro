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

package com.davils.kiro.platform.terminal.process.host

/**
 * The operating system a terminal runs on.
 *
 * @since 1.0.0
 */
public enum class TerminalSystem {
    /**
     * Linux.
     *
     * @since 1.0.0
     */
    Linux,

    /**
     * macOS.
     *
     * @since 1.0.0
     */
    MacOs,

    /**
     * Windows.
     *
     * @since 1.0.0
     */
    Windows,

    /**
     * Any other system, which has no terminals here.
     *
     * @since 1.0.0
     */
    Other,
}
