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

package com.davils.kiro.ui.window.notification

/**
 * Whether the person lets the application send notifications.
 *
 * @since 1.0.0
 */
public enum class NotificationPermission {
    /**
     * The application may send them.
     *
     * @since 1.0.0
     */
    Granted,

    /**
     * The person or an administrator refused them. Only the settings of the system change that.
     *
     * @since 1.0.0
     */
    Denied,

    /**
     * Nobody asked the person yet.
     *
     * @since 1.0.0
     */
    Undecided,
}
