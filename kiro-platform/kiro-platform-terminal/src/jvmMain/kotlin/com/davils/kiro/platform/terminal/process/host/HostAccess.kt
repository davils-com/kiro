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

import com.davils.katalog.core.FileSystem
import com.davils.kiro.platform.terminal.process.host.internal.HostNames
import com.davils.kiro.platform.terminal.process.host.internal.MountedFiles
import java.util.Locale

private val STARTS: Map<String, TerminalSystem> = mapOf(
    "linux" to TerminalSystem.Linux,
    "mac" to TerminalSystem.MacOs,
    "windows" to TerminalSystem.Windows,
)

/**
 * Reads what is known of the computer this runs on.
 *
 * @return the facts.
 * @since 1.0.0
 */
public fun hostFacts(): HostFacts {
    val name = System.getProperty("os.name").lowercase()
    val locale = Locale.getDefault()
    val parts = listOf(locale.language, locale.country).filter(String::isNotEmpty)
    val system = STARTS.entries.firstOrNull { [start, _] -> name.startsWith(start) }?.value ?: TerminalSystem.Other
    val environment = System.getenv()
    return HostFacts(
        system = system,
        environment = environment,
        home = System.getProperty("user.home"),
        language = parts.joinToString(separator = "_").ifEmpty { "en_US" },
        hostName = HostNames.of(system, environment),
    )
}

/**
 * Looks at the files of the computer through a file system, into which they are mounted read-only.
 *
 * @param files the file system.
 * @param system the operating system.
 * @return the look at the files. Close it to take the mounts away.
 * @since 1.0.0
 */
public fun hostFiles(files: FileSystem, system: TerminalSystem): HostFiles =
    MountedFiles(files = files, system = system)
