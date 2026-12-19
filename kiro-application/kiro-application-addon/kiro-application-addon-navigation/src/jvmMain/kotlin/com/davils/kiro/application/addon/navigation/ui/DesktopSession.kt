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

package com.davils.kiro.application.addon.navigation.ui

import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.core.Application

/**
 * An application that shows itself on the desktop, as its title bars, its application menu and its [ApplicationPart]s
 * see it.
 *
 * @since 1.0.0
 */
public interface DesktopSession {
    /**
     * The application.
     *
     * @since 1.0.0
     */
    public val application: Application

    /**
     * The navigation of the application.
     *
     * @since 1.0.0
     */
    public val router: Router

    /**
     * Brings the window that had the focus last to the front, or opens one of the first kind while none is open.
     *
     * @since 1.0.0
     */
    public fun show()

    /**
     * Closes every window through the leave guards of its entries and then shuts the application down. The application
     * keeps running when a guard refuses.
     *
     * @since 1.0.0
     */
    public fun quit()

    /**
     * Runs [action] on the thread of the user interface without waiting for it, such as to open a page from an entry
     * of a menu. It is cancelled when the application ended; what it throws is contained, logged and reported to the
     * failure handler of the application.
     *
     * @param action the action.
     * @since 1.0.0
     */
    public fun launch(action: suspend DesktopSession.() -> Unit)
}
