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

package com.davils.kiro.platform.audio.source

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.path.Path
import com.davils.kiro.platform.audio.source.internal.MemorySource
import com.davils.kiro.platform.audio.source.internal.VirtualSource
import kotlinx.io.bytestring.ByteString

/**
 * Returns a source of bytes in memory.
 *
 * @param bytes the bytes.
 * @return the source.
 * @since 1.0.0
 */
public fun mediaSourceOf(bytes: ByteString): MediaSource = MemorySource(bytes)

/**
 * Returns a source of a file of this file system.
 *
 * @param path the file.
 * @return the source.
 * @since 1.0.0
 */
public fun FileSystem.mediaSource(path: Path): MediaSource = VirtualSource(system = this, path = path)
