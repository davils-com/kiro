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

package com.davils.kiro.application.addon.translation

import com.davils.kaddon.core.extension.Cardinality
import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint

/**
 * The extension point through which an addon keeps what the user chose, as `language` does in the block of `Config`. It
 * takes one [LanguageStore]; a second one is refused. Without one the choice is forgotten when the application ends.
 *
 * @since 1.0.0
 */
public val LanguageStores: ExtensionPoint<LanguageStore> =
    extensionPoint(name = "kiro.translation.language-stores") { cardinality = Cardinality.Single }
