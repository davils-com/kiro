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
 * Why a notification was not sent.
 *
 * @since 1.0.0
 */
public enum class NotificationRefusal {
    /**
     * The person or an administrator does not allow notifications of the application, or nobody asked them yet.
     *
     * @since 1.0.0
     */
    NoPermission,

    /**
     * There is neither a service of the system nor a tray.
     *
     * @since 1.0.0
     */
    Unavailable,

    /**
     * The application sent more than its description allows within a minute.
     *
     * @since 1.0.0
     */
    TooMany,

    /**
     * A translated text is empty, or longer than its limit in [com.davils.kiro.application.addon.desktop.Limits].
     *
     * @since 1.0.0
     */
    InvalidText,

    /**
     * The system did not take it.
     *
     * @since 1.0.0
     */
    Failed,
}
