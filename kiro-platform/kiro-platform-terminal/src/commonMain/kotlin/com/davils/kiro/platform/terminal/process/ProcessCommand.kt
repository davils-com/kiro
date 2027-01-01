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

package com.davils.kiro.platform.terminal.process

/**
 * What to start in a terminal.
 *
 * @property program the absolute path of the program.
 * @property arguments what the program is given, without its own name.
 * @property folder the absolute path of the folder it starts in.
 * @property environment the variables of its environment, which replace those of this process.
 * @property isLogin whether a shell is to read the files of a login, which a dash before its name tells it.
 * @constructor Describes the start.
 * @since 1.0.0
 */
public class ProcessCommand(
    public val program: String,
    public val arguments: List<String> = emptyList(),
    public val folder: String,
    public val environment: Map<String, String> = emptyMap(),
    public val isLogin: Boolean = false,
) {
    /**
     * The name of the program without its folder.
     *
     * @since 1.0.0
     */
    public val name: String get() = program.substringAfterLast('/').substringAfterLast('\\')

    /**
     * Shows the name of the program, never its arguments, its folder or its environment.
     *
     * @return the command as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ProcessCommand($name, arguments=${arguments.size})"
}
