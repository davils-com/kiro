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
 * The way a notification takes to the person.
 *
 * @since 1.0.0
 */
public enum class NotificationRoute {
    /**
     * The notifications of the operating system.
     *
     * @since 1.0.0
     */
    System,

    /**
     * A bubble at the tray icon, without actions and without an answer, where the system cannot be used.
     *
     * @since 1.0.0
     */
    Tray,

    /**
     * There is none, so the application shows its messages itself.
     *
     * @since 1.0.0
     */
    None,
}
