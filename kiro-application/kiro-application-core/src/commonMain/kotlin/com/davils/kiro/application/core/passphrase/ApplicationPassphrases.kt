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
package com.davils.kiro.application.core.passphrase

import com.davils.kaddon.core.extension.Cardinality
import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint

/**
 * The extension point through which an addon lets an application ask its user for a passphrase. It takes one
 * [PassphrasePrompt]; a second one is refused.
 *
 * The application declares it and asks through it: an addon finds the prompt under the id
 * `com.davils.kiro.application` as a [PassphrasePrompt], which answers [PassphraseAnswer.Unavailable] as long as no
 * addon brought one.
 *
 * @since 1.0.0
 */
public val ApplicationPassphrases: ExtensionPoint<PassphrasePrompt> =
    extensionPoint(name = "kiro.application.passphrase") { cardinality = Cardinality.Single }
