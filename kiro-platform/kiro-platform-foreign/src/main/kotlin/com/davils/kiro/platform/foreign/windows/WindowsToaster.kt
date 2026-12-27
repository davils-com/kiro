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

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding

/**
 * Shows the notifications of an application on Windows, its toasts.
 *
 * @param application the identifier of the application, its `AppUserModelID`, which Windows has to know.
 * @param listener hears what becomes of the toasts until [close].
 * @throws IllegalStateException if Windows shows no toasts.
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class WindowsToaster(application: String, listener: WindowsToastListener) {
    init {
        NativeLibrary.checkPresent()
    }

    private val toaster: Long = ToastLibrary.open(application = application, listener = ToastCalls(listener))

    /**
     * Asks whether toasts of the application are shown.
     *
     * @return a number of `NotificationSetting`, `0` when they are shown.
     * @throws IllegalStateException if Windows does not tell it, as before the first toast of an application.
     * @since 1.0.0
     */
    public fun setting(): Int = ToastLibrary.setting(toaster)

    /**
     * Shows a toast. One with the same tag is replaced.
     *
     * @param tag names the toast, with at most 64 characters.
     * @param content the toast in the XML of Windows.
     * @throws IllegalStateException if the content is no toast or Windows refuses it.
     * @since 1.0.0
     */
    public fun show(tag: String, content: String) {
        ToastLibrary.show(toaster = toaster, tag = tag, content = content)
    }

    /**
     * Takes a toast from the screen and from the notification center.
     *
     * @param tag the tag of the toast.
     * @throws IllegalStateException if Windows refuses.
     * @since 1.0.0
     */
    public fun remove(tag: String) {
        ToastLibrary.remove(toaster = toaster, tag = tag)
    }

    /**
     * Stops listening. Toasts that are shown stay.
     *
     * @since 1.0.0
     */
    public fun close() {
        ToastLibrary.close(toaster)
    }
}
