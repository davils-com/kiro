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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kiro.platform.web.drive.internal.remote.RemoteLink
import com.davils.kiro.platform.web.drive.internal.remote.RemoteStarter
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding

@DavilsPlatformBinding
internal class HelperProcesses : RemoteStarter, PixelOpener {
    @Volatile
    private var last: Process? = null

    override fun start(): RemoteLink? {
        val path = HelperMemory.path() ?: return null
        val builder = ProcessBuilder(path).redirectError(ProcessBuilder.Redirect.DISCARD)
        builder.environment().keys.retainAll(HelperEnvironment::isKnown)
        val process = builder.start()
        last = process
        return HelperProcess(process)
    }

    override fun open(descriptor: Int, size: Long): PixelSource? =
        last?.let { process -> SharedPixels.open(process = process.pid(), descriptor = descriptor, size = size) }
}
