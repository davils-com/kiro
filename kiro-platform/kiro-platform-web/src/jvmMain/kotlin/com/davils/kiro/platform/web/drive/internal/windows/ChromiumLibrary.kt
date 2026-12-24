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

package com.davils.kiro.platform.web.drive.internal.windows

import com.davils.kiroplatformweb.jni.KreateNativeLoader
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated

@DavilsPlatformBinding
internal object ChromiumLibrary {
    private const val NAME: String = "kiro_platform_web"

    private val isLoaded: Boolean by lazy {
        isolated { KreateNativeLoader.load(NAME) }.isSuccess
    }

    val isPresent: Boolean get() = isLoaded && version() != null

    external fun version(): String?

    external fun open(): Long

    external fun send(page: Long, message: ByteArray): Boolean

    external fun receive(page: Long): ByteArray?

    external fun close(page: Long)
}
