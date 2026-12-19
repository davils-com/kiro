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

package com.davils.kiro.application.addon.translation.config

import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.translation.config.internal.LanguageConnector

/**
 * Keeps the language of the application, at most once, in `language.yaml`: the language and the region, each as the
 * system has them or chosen by the user. A change in the application is written to the text, and a change of the text
 * shows at once.
 *
 * The application installs the addon `Translation`. The text has no profiles and lies at the root of `config://`. One
 * that is not valid never keeps the application from starting: it speaks the language of the system, the health is
 * degraded and the text stays as it is until it is repaired. A language the application does not offer leads to the
 * closest one and a warning. An administrator sets the language for everyone with the same text in the shared directory
 * and enforces it with the one in the policy; `Translator.enforcement` tells a menu for it to be disabled.
 *
 * @since 1.0.0
 */
public fun ConfigBuilder.language() {
    connect(LanguageConnector())
}
