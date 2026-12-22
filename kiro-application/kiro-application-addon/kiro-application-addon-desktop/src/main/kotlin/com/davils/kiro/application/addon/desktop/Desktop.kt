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

package com.davils.kiro.application.addon.desktop

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.addon.desktop.internal.DesktopShellImpl
import com.davils.kiro.application.addon.desktop.internal.NotificationCenter
import com.davils.kiro.application.addon.desktop.internal.NotificationPart
import com.davils.kiro.application.addon.desktop.internal.PassphraseDialog
import com.davils.kiro.application.addon.desktop.internal.SplashScreen
import com.davils.kiro.application.addon.desktop.internal.TrayBubbles
import com.davils.kiro.application.addon.desktop.internal.TrayPart
import com.davils.kiro.application.addon.desktop.internal.TrayPresence
import com.davils.kiro.application.addon.desktop.notification.applicationIdOf
import com.davils.kiro.application.addon.navigation.ui.ApplicationDialogs
import com.davils.kiro.application.addon.navigation.ui.ApplicationParts
import com.davils.kiro.application.addon.navigation.ui.StartScreens
import com.davils.kiro.application.core.passphrase.ApplicationPassphrases
import java.util.concurrent.atomic.AtomicReference

private const val ID: String = "com.davils.kiro.desktop"

/**
 * What an application has on the desktop besides its windows, configured by [DesktopBuilder] and installed next to
 * `Navigation` with `install(Desktop) { … }`; its id is `com.davils.kiro.desktop`.
 *
 * - **The splash screen** shows from before the first addon starts until the first window drew itself, with the addons
 *   the application gives a label as its steps. When the start fails, it says so and stays until the user closes it.
 * - **The tray** shows an icon of the operating system with a menu from the moment the application runs until its
 *   shutdown ended, also while no window is open. Other addons add entries through [TrayEntries].
 * - **The notifications** are those of the operating system, with actions and an answer, and bubbles at the tray where
 *   the system cannot be used. They work from the start on, also while no window is open, and those with actions are
 *   taken back when the application ends, because nothing could carry them out any more.
 * - **The question for a passphrase** shows in a window of its own whenever another addon asks for one, such as
 *   `Secrets` on a computer without a keychain, also while the application starts.
 *
 * The first two are shown by `run()` of the application, with the theme that `Navigation` sets in its `ui { }`; a
 * navigation without one, and a host that `kiro { }` did not describe, refuse the addon. The windows themselves are
 * described in the `ui { }` of `Navigation`.
 *
 * Code of the application that fails in the menu of the tray is contained, logged without its message and reported to
 * the failure handler with an origin of the kind `desktop`.
 *
 * The instance is the [DesktopShell], through which other addons send notifications.
 *
 * @since 1.0.0
 */
public val Desktop: Addon<DesktopBuilder, DesktopConfiguration, DesktopShell> =
    createAddon(id = ID, configuration = ::DesktopBuilder) {
        val entries = declare(TrayEntries)
        val tray = configuration.tray
        val presence = TrayPresence(
            TrayBubbles(
                id = configuration.notifications?.applicationId ?: applicationIdOf(host.name),
                isDescribed = tray != null,
            ),
        )
        val running = AtomicReference<NotificationCenter?>(null)
        configuration.splash?.let { splash -> extend(StartScreens, SplashScreen(splash = splash, identity = host)) }
        tray?.let { described ->
            extend(
                ApplicationParts,
                TrayPart(tray = described, name = host.name, contributions = entries, presence = presence),
            )
        }
        extend(ApplicationParts, NotificationPart(center = running::get))
        val passphrases = PassphraseDialog()
        extend(ApplicationDialogs, passphrases)
        extend(ApplicationPassphrases, passphrases)
        start {
            val center = NotificationCenter(
                context = this,
                configuration = configuration.notifications,
                tray = presence.bubbles,
            )
            running.set(center)
            DesktopShellImpl(notifications = center, trayVisibility = presence.visibility)
        }
        started { running.get()?.begin() }
        stop { _ -> running.getAndSet(null)?.close() }
    }
