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
import com.davils.kheck.konfig.settings.LoggingSettings
import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.config.OnInvalidText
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
 * The settings of [defaults] lie below every text, which changes them one by one: `sinks: {file: {level: warn}}` keeps
 * the rest of a file sink with the name `file`. What an application writes unless somebody says otherwise belongs there
 * and not into the code, where no text could change it. A key of a chain or of a mask never belongs there: a reference
 * to a secret is trusted in a text only.
 *
 * With [OnInvalidText.Defaults] a text that is not valid leaves the defaults and what is left of the texts, so that a
 * typing error does not keep an application from its start. Settings the logging itself refuses, such as a sink the
 * code declares as well, and a policy that is not valid refuse the start either way.
 *
 * @param environmentPrefix the prefix of the environment variables that override a value, such as `LOGGING_LEVEL`, or
 *   `null` for none.
 * @param defaults the settings where no text sets one.
 * @param onInvalid what happens when a text is not valid when the application starts.
 * @since 1.0.0
 */
public fun ConfigBuilder.logging(
    environmentPrefix: String? = DEFAULT_ENVIRONMENT_PREFIX,
    defaults: LoggingSettings = LoggingSettings(),
    onInvalid: OnInvalidText = OnInvalidText.Refuse,
) {
    connect(LoggingConnector(environmentPrefix = environmentPrefix, defaults = defaults, onInvalid = onInvalid))
}
