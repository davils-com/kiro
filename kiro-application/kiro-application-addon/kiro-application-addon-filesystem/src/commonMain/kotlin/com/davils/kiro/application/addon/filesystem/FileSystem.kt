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

package com.davils.kiro.application.addon.filesystem

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.filesystem.internal.FileSystemSession
import com.davils.katalog.core.FileSystem as KatalogFileSystem

private const val ID: String = "com.davils.kiro.filesystem"

/**
 * The file system of an application, which runs Katalog, configured by [FileSystemBuilder] and installed with
 * `install(FileSystem)`; its id is `com.davils.kiro.filesystem`. It is the only part of Kiro that touches a file.
 *
 * Without a block it mounts the storage of the application, accessible to its user only:
 *
 * | Scheme | On the desktop | In the browser |
 * |---|---|---|
 * | `config`, `data`, `cache`, `state`, `logs` | the directories of the system | the files of the origin |
 * | `runtime` | the directory of the session, where there is one | - |
 * | `system` | the configuration every user of the machine shares, read-only | - |
 * | `policy` | what an administrator enforces, `policy` below `system`, read-only | - |
 *
 * The addon does not start when it cannot reach the storage, or when the user of the application can change the
 * directory of the policy. The places of `system` and `policy` never come from an environment variable, because the
 * user sets those.
 *
 * A shared directory that is not there when the application starts is looked for every 30 seconds and taken up without
 * a restart once an administrator creates it, unless the user can change it.
 *
 * Katalog runs with the clock, the meters, the tracer, the event bus and the logger of the host. The file system closes
 * as the last task of the shutdown, after the logging that may still write to it, and when the addon is unloaded.
 *
 * The name is that of the instance, the [FileSystem][KatalogFileSystem] of Katalog.
 *
 * @since 1.0.0
 */
public val FileSystem: Addon<FileSystemBuilder, FileSystemConfiguration, KatalogFileSystem> =
    createAddon(id = ID, configuration = ::FileSystemBuilder) {
        val session = FileSystemSession(configuration = configuration, storage = configuration.storageOf(host.name))
        val longest = configuration.closeTimeout
        health { files -> HealthStatus.Down.takeIf { files.isClosed } ?: HealthStatus.Up }
        shutdown { _ ->
            flush {
                task("$ID.close") {
                    timeout = longest
                    session.flushing().forEach { task -> after(task) }
                    action { session.close() }
                }
            }
        }
        start { session.open(this) }
        stop { _ -> if (!shutdown.isStarted) session.close() }
    }
