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

package com.davils.kiro.platform.web.policy

/**
 * What a page can ask for beyond showing itself. What is not named here, such as a picture of the screen, no page gets
 * on macOS and Linux, whatever the policy says.
 *
 * @since 1.0.0
 */
public enum class WebPermission {
    /**
     * Pictures of the camera.
     *
     * @since 1.0.0
     */
    Camera,

    /**
     * Sound of the microphone, and speech that macOS turns into text.
     *
     * @since 1.0.0
     */
    Microphone,

    /**
     * The place of the device. WebKit asks for it from macOS 27 on; before that no page gets it there.
     *
     * @since 1.0.0
     */
    Location,

    /**
     * Messages of the system. No page gets them on macOS, where WebKit does not ask the application.
     *
     * @since 1.0.0
     */
    Notifications,
}
