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

package com.davils.kiro.application.addon.autostart

import com.davils.kiro.application.addon.autostart.internal.AutostartPlatform
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Describes the addon [Autostart] in `install(Autostart) { … }`. Every value has a default.
 *
 * Not thread-safe; it is used by one thread while the application is described and cannot be changed after it was
 * built.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class AutostartBuilder internal constructor() : ValidatingBuilder<AutostartConfiguration>() {
    override val subject: String get() = "autostart"

    /**
     * The absolute path of the program the entry starts, such as the `.app` bundle on macOS or the executable of the
     * installation elsewhere, often `System.getProperty("jpackage.app-path")` of a packaged application; `null` by
     * default. Without it only the login item of a signed bundle on macOS works, and every other platform is
     * [AutostartState.Unsupported]. The addon never guesses it, because the process of a development run is the JVM.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var launcher: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The id that names the entry: the file `<appId>.plist` of a launch agent, `<appId>.desktop` on Linux and the
     * value of the Run key on Windows, such as `com.acme.shop`; the name of the application by default.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var appId: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The name an entry shows, such as the `Name` of a desktop entry; the name of the application by default.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var name: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The reason the background portal of Flatpak shows when it asks the user; `null`, the default, for none.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var reason: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Whether the application starts at login while neither the user nor the policy said otherwise; `false` by
     * default.
     *
     * @throws IllegalStateException if the builder was already built.
     * @since 1.0.0
     */
    public var isEnabledByDefault: Boolean = false
        set(value) {
            checkOpen()
            field = value
        }

    internal var platform: AutostartPlatform? = null

    override fun assemble(): AutostartConfiguration = AutostartConfiguration(
        launcher = launcher,
        appId = appId,
        name = name,
        reason = reason,
        isEnabledByDefault = isEnabledByDefault,
        platform = platform,
    )
}
