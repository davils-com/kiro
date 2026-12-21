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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal

/**
 * A root of the registry of Windows. Kiro writes below [CurrentUser] only; [LocalMachine] is read, such as for a
 * policy of an administrator.
 *
 * @property handle the predefined handle of the root, as `winreg.h` defines it.
 * @since 1.0.0
 */
@DavilsInternal
public enum class RegistryRoot(public val handle: Int) {
    /**
     * `HKEY_CURRENT_USER`.
     *
     * @since 1.0.0
     */
    CurrentUser(handle = 0x80000001.toInt()),

    /**
     * `HKEY_LOCAL_MACHINE`, read only.
     *
     * @since 1.0.0
     */
    LocalMachine(handle = 0x80000002.toInt()),
}
