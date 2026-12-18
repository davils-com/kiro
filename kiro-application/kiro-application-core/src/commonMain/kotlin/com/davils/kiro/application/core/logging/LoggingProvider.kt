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

package com.davils.kiro.application.core.logging

/**
 * Opens the logging of an application; the extension an addon hands [ApplicationLoggings].
 *
 * @since 1.0.0
 */
public interface LoggingProvider {
    /**
     * Opens the logging, once. The application calls it as soon as its host is described, and while an addon that
     * brings the logging is loaded, before that addon starts.
     *
     * @param context what the application offers the logging.
     * @return the open logging, which the application closes.
     * @throws com.davils.kore.core.validation.report.ValidationException if the logging is described wrongly; its
     *   violations join the report of the application under the addon.
     * @since 1.0.0
     */
    public fun open(context: LoggingContext): ApplicationLogging
}
