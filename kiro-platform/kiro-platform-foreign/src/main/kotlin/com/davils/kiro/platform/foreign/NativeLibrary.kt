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

package com.davils.kiro.platform.foreign

import com.davils.kiroplatformforeign.jni.KreateNativeLoader
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated

/**
 * The native library of Kiro, which calls what the foreign function API of the JDK cannot call safely: COM and WinRT on
 * Windows, whose interfaces the compiler knows from the headers of Windows, and Objective-C on macOS, whose exceptions
 * would end the process. Linux needs none.
 *
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public object NativeLibrary {
    private const val NAME: String = "kiro_platform_foreign"

    private val isLoaded: Boolean by lazy { isolated { KreateNativeLoader.load(NAME) }.isSuccess }

    /**
     * Whether the library can be called. It is loaded with the first question, but never while the JVM runs without
     * `--enable-native-access`, because loading it would allow native access to the whole process.
     *
     * @since 1.0.0
     */
    public val isPresent: Boolean get() = Foreign.isAllowed && isLoaded

    internal fun checkPresent() {
        check(isPresent) { "The native library of Kiro is not here" }
    }
}
