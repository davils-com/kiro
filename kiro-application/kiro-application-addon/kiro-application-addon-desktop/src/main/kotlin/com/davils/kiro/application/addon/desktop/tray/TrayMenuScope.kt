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

package com.davils.kiro.application.addon.desktop.tray

import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.menu.MenuScope

/**
 * Declares the entries of the menu of a tray: those of every menu of Kiro, and those that show and quit the
 * application.
 *
 * What a callback of an entry throws is contained, logged and reported to the failure handler of the application.
 *
 * @since 1.0.0
 */
public interface TrayMenuScope : MenuScope {
    /**
     * The application on the desktop.
     *
     * @since 1.0.0
     */
    public val session: DesktopSession

    /**
     * Whether the application shows itself dark, so that a checkbox for it follows the theme.
     *
     * @since 1.0.0
     */
    public val isDark: Boolean

    /**
     * The language and the formats of the application; the menu is described again when they change.
     *
     * @since 1.0.0
     */
    public val formats: Formats

    /**
     * Returns the text of a message in the language of the application, such as for the label of an entry.
     *
     * @return the text.
     * @since 1.0.0
     */
    public fun Message.text(): String = text(formats)

    /**
     * Adds an entry that brings the window that had the focus last to the front, or opens one while none is open.
     *
     * @param label the text of the entry.
     * @since 1.0.0
     */
    public fun show(label: String)

    /**
     * Adds an entry that brings the window that had the focus last to the front, or opens one while none is open.
     *
     * @param label the translated text of the entry.
     * @since 1.0.0
     */
    public fun show(label: Message)

    /**
     * Adds an entry that closes every window through its leave guards and then shuts the application down.
     *
     * @param label the text of the entry.
     * @since 1.0.0
     */
    public fun quit(label: String)

    /**
     * Adds an entry that closes every window through its leave guards and then shuts the application down.
     *
     * @param label the translated text of the entry.
     * @since 1.0.0
     */
    public fun quit(label: Message)

    /**
     * Places the entries other addons add through [com.davils.kiro.application.addon.desktop.TrayEntries] here. A menu
     * that does not call it shows them at its end, after a separator. A second call has no effect.
     *
     * @since 1.0.0
     */
    public fun contributions()
}
