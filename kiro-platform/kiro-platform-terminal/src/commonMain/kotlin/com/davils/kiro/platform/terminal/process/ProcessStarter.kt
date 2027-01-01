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

import com.davils.kiro.platform.terminal.TerminalSize

/**
 * Starts programs in terminals of the operating system.
 *
 * @since 1.0.0
 */
public fun interface ProcessStarter {
    /**
     * Starts a program in a terminal of its own, which controls it.
     *
     * @param command what to start.
     * @param size how large the terminal is.
     * @param output takes what the program writes.
     * @return the running program, or why it did not start.
     * @since 1.0.0
     */
    public fun start(command: ProcessCommand, size: TerminalSize, output: ProcessOutput): ProcessStart
}
