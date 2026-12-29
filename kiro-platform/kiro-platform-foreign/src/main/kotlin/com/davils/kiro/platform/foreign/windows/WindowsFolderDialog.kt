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

import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding

/**
 * The dialog of Windows in which a person picks a directory, `IFileOpenDialog` with `FOS_PICKFOLDERS`.
 *
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public object WindowsFolderDialog {
    /**
     * Shows the dialog over the window of the application that has the focus and waits until the person closes it.
     *
     * Call it on a thread of its own that nothing else uses: the dialog makes it a single-threaded apartment and runs
     * its messages there.
     *
     * @param title the title, or an empty text for the one of Windows.
     * @param start the absolute path of the directory it opens in, or an empty text. One that does not exist is
     * ignored.
     * @return the absolute path of the directory, or `null` when the person cancelled.
     * @throws IllegalStateException if Windows shows no dialog.
     * @since 1.0.0
     */
    public fun ask(title: String, start: String): String? {
        NativeLibrary.checkPresent()
        return FolderLibrary.ask(title = title, start = start)
    }
}
