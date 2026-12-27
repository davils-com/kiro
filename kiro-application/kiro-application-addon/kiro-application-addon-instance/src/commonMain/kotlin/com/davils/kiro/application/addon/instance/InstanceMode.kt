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

package com.davils.kiro.application.addon.instance

/**
 * Whether an application runs once per user, host and installation or as often as it is started.
 *
 * @since 1.0.0
 */
public enum class InstanceMode {
    /**
     * One instance per user, host and installation: a later start hands its arguments, files and links to the running
     * instance and ends.
     *
     * @since 1.0.0
     */
    Single,

    /**
     * Every start runs on its own; nothing is elected and nothing is forwarded.
     *
     * @since 1.0.0
     */
    Multiple,
}
