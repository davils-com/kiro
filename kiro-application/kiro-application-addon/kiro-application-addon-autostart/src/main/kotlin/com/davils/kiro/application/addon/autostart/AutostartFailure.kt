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

/**
 * Why the autostart is [AutostartState.Broken].
 *
 * @since 1.0.0
 */
public enum class AutostartFailure {
    /**
     * The launcher or the bundle lies below the temporary directory of the system or the downloads of the user, so
     * the addon writes no entry that points there.
     *
     * @since 1.0.0
     */
    UntrustedLauncher,

    /**
     * The launcher or the bundle is not there, so the addon writes no entry that points nowhere.
     *
     * @since 1.0.0
     */
    MissingLauncher,

    /**
     * The launcher is neither a file nor an `.app` bundle, or it cannot be written into the entry of this platform,
     * such as a path of another system or one with a character the entry cannot hold.
     *
     * @since 1.0.0
     */
    InvalidLauncher,

    /**
     * The entry could not be read, written, moved or removed through the file system.
     *
     * @since 1.0.0
     */
    Storage,

    /**
     * The entry is larger than [Limits.MAX_ENTRY_BYTES]. The addon no longer reports it: it never writes such an entry,
     * so one that large counts as one that points elsewhere and is replaced or removed, see [AutostartEvent.Tampered].
     *
     * @since 1.0.0
     */
    Oversized,

    /**
     * The registry of Windows refused to read, write or delete the value.
     *
     * @since 1.0.0
     */
    Registry,

    /**
     * `SMAppService` of macOS refused to register or remove the application.
     *
     * @since 1.0.0
     */
    ServiceManagement,

    /**
     * The background portal of Flatpak could not be reached, refused the request or did not answer within
     * [Limits.PORTAL_TIMEOUT].
     *
     * @since 1.0.0
     */
    Portal,
}
