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

import com.davils.kiro.application.addon.desktop.notification.NotificationsBuilder
import com.davils.kiro.application.addon.desktop.notification.NotificationsConfiguration
import com.davils.kiro.application.addon.desktop.splash.SplashBuilder
import com.davils.kiro.application.addon.desktop.splash.SplashConfiguration
import com.davils.kiro.application.addon.desktop.tray.TrayBuilder
import com.davils.kiro.application.addon.desktop.tray.TrayConfiguration
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Describes the addon [Desktop]: its splash screen, its tray and its notifications, each at most once. What is not
 * described is not shown.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class DesktopBuilder internal constructor() : ValidatingBuilder<DesktopConfiguration>() {
    private var splash: SplashConfiguration? = null
    private var tray: TrayConfiguration? = null
    private var notifications: NotificationsConfiguration? = null

    override val subject: String get() = "desktop"

    /**
     * Describes the splash screen.
     *
     * @param block describes it.
     * @since 1.0.0
     */
    public fun splash(block: SplashBuilder.() -> Unit = {}) {
        val described = nested(builder = SplashBuilder(), property = DesktopConfiguration::splash, block = block)
        splash = described ?: splash
    }

    /**
     * Describes the tray.
     *
     * @param block describes it.
     * @since 1.0.0
     */
    public fun tray(block: TrayBuilder.() -> Unit) {
        val described = nested(builder = TrayBuilder(), property = DesktopConfiguration::tray, block = block)
        tray = described ?: tray
    }

    /**
     * Describes the notifications of the system. Without it, notifications go to the tray only.
     *
     * @param block describes them.
     * @since 1.0.0
     */
    public fun notifications(block: NotificationsBuilder.() -> Unit = {}) {
        val described = nested(
            builder = NotificationsBuilder(),
            property = DesktopConfiguration::notifications,
            block = block,
        )
        notifications = described ?: notifications
    }

    override fun assemble(): DesktopConfiguration =
        DesktopConfiguration(splash = splash, tray = tray, notifications = notifications)
}
