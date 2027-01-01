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
 * Looks at the files of the computer without changing or starting any.
 *
 * @since 1.0.0
 */
public interface HostFiles {
    /**
     * Reads a file.
     *
     * @param path the absolute path.
     * @return its text, or `null` when it cannot be read.
     * @since 1.0.0
     */
    public suspend fun text(path: String): String?

    /**
     * Tells whether a file can be started.
     *
     * @param path the absolute path.
     * @return whether it is there and may be started.
     * @since 1.0.0
     */
    public suspend fun isProgram(path: String): Boolean

    /**
     * Tells whether a file is there.
     *
     * @param path the absolute path.
     * @return whether it is a file.
     * @since 1.0.0
     */
    public suspend fun isFile(path: String): Boolean

    /**
     * Tells whether a folder is there.
     *
     * @param path the absolute path.
     * @return whether it is a folder.
     * @since 1.0.0
     */
    public suspend fun isFolder(path: String): Boolean

    /**
     * Follows the links of a path, so that two paths of one file can be told.
     *
     * @param path the absolute path.
     * @return the path the links lead to.
     * @since 1.0.0
     */
    public suspend fun realOf(path: String): String

    /**
     * Lets go of what was opened to look.
     *
     * @since 1.0.0
     */
    public suspend fun close()
}
