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

package com.davils.kiro.application.addon.logging.config

import com.davils.kheck.konfig.DEFAULT_ENVIRONMENT_PREFIX
import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.logging.config.internal.LoggingConnector

/**
 * Makes the logging of the application configurable, at most once, through `logging.yaml`, or `logging/logging.yaml`
 * next to the texts of its profiles once the application declares profiles: the levels, the loggers, the console and
 * the files, their rotation and retention, the masking, the sampling and the enrichment, as the configuration `logging`
 * of kheck describes them.
 *
 * The application installs the addon `Logging`. The logging opens with the settings of the code, before any file can be
 * read, and takes the text over when the configurations open; it follows every change. A section, a sink or a logger
 * belongs either to the code or to the text: settings that declare one twice refuse the start, and while the
 * application runs keep the settings before and degrade the health. A file sink writes to the file system of the
 * application, such as `logs://studio.log`, until the last record of the shutdown.
 *
 * The section `intake` is left out, which a record at the level `Warn` says: the queue of the logging is there before
 * the text and belongs to the code.
 *
 * @param environmentPrefix the prefix of the environment variables that override a value, such as `LOGGING_LEVEL`, or
 *   `null` for none.
 * @since 1.0.0
 */
public fun ConfigBuilder.logging(environmentPrefix: String? = DEFAULT_ENVIRONMENT_PREFIX) {
    connect(LoggingConnector(environmentPrefix))
}
