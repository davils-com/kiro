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

package com.davils.kiro.application.addon.desktop.notification

/**
 * When the person is asked whether the application may send notifications. Only macOS asks.
 *
 * @since 1.0.0
 */
public enum class PermissionRequest {
    /**
     * When the first notification is sent, so that the person sees what it is about.
     *
     * @since 1.0.0
     */
    OnFirstNotification,

    /**
     * When the application starts.
     *
     * @since 1.0.0
     */
    OnStart,

    /**
     * Only when the application calls [Notifications.requestPermission], such as from its settings.
     *
     * @since 1.0.0
     */
    ByApplication,
}
