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

package com.davils.kiro.application.addon.system.internal

internal class BusPlace(val service: String, val path: String, val interfaceName: String) {
    override fun toString(): String = "BusPlace($service)"

    companion object {
        val Login: BusPlace = BusPlace(
            service = "org.freedesktop.login1",
            path = "/org/freedesktop/login1",
            interfaceName = "org.freedesktop.login1.Manager",
        )

        val Network: BusPlace = BusPlace(
            service = "org.freedesktop.NetworkManager",
            path = "/org/freedesktop/NetworkManager",
            interfaceName = "org.freedesktop.NetworkManager",
        )

        val Time: BusPlace = BusPlace(
            service = "org.freedesktop.timedate1",
            path = "/org/freedesktop/timedate1",
            interfaceName = "org.freedesktop.timedate1",
        )

        val Locale: BusPlace = BusPlace(
            service = "org.freedesktop.locale1",
            path = "/org/freedesktop/locale1",
            interfaceName = "org.freedesktop.locale1",
        )

        val Portal: BusPlace = BusPlace(
            service = "org.freedesktop.portal.Desktop",
            path = "/org/freedesktop/portal/desktop",
            interfaceName = "org.freedesktop.portal.Inhibit",
        )

        val Watched: List<BusPlace> = listOf(Login, Network, Time, Locale)
    }
}
