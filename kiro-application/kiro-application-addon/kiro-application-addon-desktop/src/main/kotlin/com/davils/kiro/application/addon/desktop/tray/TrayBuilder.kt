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

import androidx.compose.runtime.Composable
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.ui.window.tray.TrayIcon
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Describes the tray of the addon Desktop; only its [icon] is required.
 *
 * An application that stays in its tray without a window opens window kinds whose last window keeps it running, with
 * `onLastClosed = LastWindowPolicy.KeepRunning`.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class TrayBuilder internal constructor() : ValidatingBuilder<TrayConfiguration>() {
    private var icon: (@Composable () -> TrayIcon)? = null
    private var menu: TrayMenuScope.() -> Unit = {}
    private var action: DesktopSession.() -> Unit = { show() }
    private var unsupported: DesktopSession.() -> Unit = {}

    override val subject: String get() = "tray"

    /**
     * The text shown while the pointer rests on the icon; the name of the identity of the application by default.
     *
     * @since 1.0.0
     */
    public var tooltip: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Sets the images of the icon; required.
     *
     * @param icon returns the images, which the tray chooses from by the platform and the theme of the system.
     * @since 1.0.0
     */
    public fun icon(icon: @Composable () -> TrayIcon) {
        checkOpen()
        this.icon = icon
    }

    /**
     * Declares the entries of the menu of the icon. It runs again when a state it reads changes.
     *
     * @param menu declares the entries.
     * @since 1.0.0
     */
    public fun menu(menu: TrayMenuScope.() -> Unit) {
        checkOpen()
        this.menu = menu
    }

    /**
     * Sets what happens when the user activates the icon, by a double click on Windows; the application shows a window
     * by default.
     *
     * @param action called when the user activates the icon.
     * @since 1.0.0
     */
    public fun action(action: DesktopSession.() -> Unit) {
        checkOpen()
        this.action = action
    }

    /**
     * Sets what happens on a desktop without a tray, such as GNOME without the AppIndicator extension, so that the
     * application offers another way back to its windows.
     *
     * @param action called once when the operating system has no tray.
     * @since 1.0.0
     */
    public fun unsupported(action: DesktopSession.() -> Unit) {
        checkOpen()
        unsupported = action
    }

    override fun assemble(): TrayConfiguration = TrayConfiguration(
        tooltip = tooltip,
        icon = icon,
        menu = menu,
        action = action,
        unsupported = unsupported,
    )
}
