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

package com.davils.kiro.ui.window.tray.linux.internal

internal object BusNames {
    const val BUS: String = "org.freedesktop.DBus"

    const val BUS_PATH: String = "/org/freedesktop/DBus"

    const val PROPERTIES: String = "org.freedesktop.DBus.Properties"

    const val INTROSPECTABLE: String = "org.freedesktop.DBus.Introspectable"

    const val PEER: String = "org.freedesktop.DBus.Peer"

    const val WATCHER: String = "org.kde.StatusNotifierWatcher"

    const val WATCHER_PATH: String = "/StatusNotifierWatcher"

    const val ITEM: String = "org.kde.StatusNotifierItem"

    const val ITEM_PATH: String = "/StatusNotifierItem"

    const val MENU: String = "com.canonical.dbusmenu"

    const val MENU_PATH: String = "/MenuBar"

    const val NO_MENU_PATH: String = "/NO_DBUSMENU"

    const val INVALID_ARGUMENTS: String = "org.freedesktop.DBus.Error.InvalidArgs"

    const val UNKNOWN_PROPERTY: String = "org.freedesktop.DBus.Error.UnknownProperty"

    const val READ_ONLY: String = "org.freedesktop.DBus.Error.PropertyReadOnly"
}
