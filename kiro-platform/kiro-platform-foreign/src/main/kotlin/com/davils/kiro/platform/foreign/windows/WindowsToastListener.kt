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

import com.davils.kore.core.annotation.DavilsInternal

/**
 * Hears what becomes of the toasts of a [WindowsToaster], on a thread of the system. An exception it throws is
 * contained.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface WindowsToastListener {
    /**
     * A person chose a toast or one of its buttons.
     *
     * @param tag the tag of the toast.
     * @param arguments the arguments of the button, or an empty text for the toast itself.
     * @since 1.0.0
     */
    public fun activated(tag: String, arguments: String)

    /**
     * A toast left the screen.
     *
     * @param tag the tag of the toast.
     * @param reason why, a number of `ToastDismissalReason`. Only `0` means that a person closed it.
     * @since 1.0.0
     */
    public fun dismissed(tag: String, reason: Int)

    /**
     * Windows did not show a toast it had taken.
     *
     * @param tag the tag of the toast.
     * @param code why, an `HRESULT`.
     * @since 1.0.0
     */
    public fun failed(tag: String, code: Int)
}
