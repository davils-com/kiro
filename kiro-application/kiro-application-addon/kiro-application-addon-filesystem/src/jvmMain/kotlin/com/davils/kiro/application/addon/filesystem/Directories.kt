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

import com.davils.katalog.directories.DirectoriesBuilder
import com.davils.katalog.directories.HostPath
import com.davils.kiro.application.addon.filesystem.internal.DirectorySource

/**
 * Moves the storage of the application, at most once, such as into a portable root next to the program.
 *
 * @param shared the directory the schemes `system` and `policy` are mounted from; by default the directory the
 *   operating system has for the configuration every user shares, such as `/etc/xdg/studio`, and none with a portable
 *   root. It has to belong to an administrator, and only an administrator may be able to write to it.
 * @param block the directories, as Katalog describes them; the name of the application is set.
 * @since 1.0.0
 */
public fun FileSystemBuilder.directories(shared: HostPath? = null, block: DirectoriesBuilder.() -> Unit = {}) {
    storeIn(DirectorySource(shared = shared, configure = block))
}
