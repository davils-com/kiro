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

package com.davils.kiro.ui.transfer.content

import com.davils.kiro.ui.transfer.content.internal.DiskFile
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import java.nio.file.Path

/**
 * Creates a file to copy or to drag out of the application. It is looked at only when somebody asks for its size or
 * takes it.
 *
 * @param path where the file or the directory lies.
 * @param dispatcher where the file is read.
 * @return the file.
 * @since 1.0.0
 */
public fun transferFile(path: Path, dispatcher: CoroutineDispatcher = Dispatchers.IO): TransferFile =
    DiskFile(path = path.toAbsolutePath(), dispatcher = dispatcher)

/**
 * Where the file lies on the disk, or `null` for a file that is on none. Who dropped a file chose its place, so check
 * it before you keep or follow it.
 *
 * @since 1.0.0
 */
public val TransferFile.path: Path?
    get() = (this as? DiskFile)?.path
