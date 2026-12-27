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

package com.davils.kiro.application.addon.filesystem

/**
 * What happens when the user of the application can change the directory an administrator enforces values in, so that
 * nothing is enforced: when a file, a directory or the target of a link does not belong to an administrator or lets
 * someone else write.
 *
 * @since 1.0.0
 */
public enum class ChangeablePolicy {
    /**
     * The application does not start.
     *
     * @since 1.0.0
     */
    Refuse,

    /**
     * The application starts and logs it at the level `Warn`, such as on the machine of a developer or where the
     * application runs with the rights of an administrator.
     *
     * @since 1.0.0
     */
    Warn,
}
