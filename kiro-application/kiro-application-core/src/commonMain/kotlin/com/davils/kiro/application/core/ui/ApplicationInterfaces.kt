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

package com.davils.kiro.application.core.ui

import com.davils.kaddon.core.extension.Cardinality
import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint

/**
 * The extension point through which an addon shows the application to its user, such as `Navigation` of
 * `kiro-application-addon-navigation` with its `ui { }`. It takes one [ApplicationInterface]; a second one is refused.
 *
 * The application declares it, so an addon that extends it is refused in a host that `kiro { }` did not describe.
 * [com.davils.kiro.application.core.Application.run] hands itself to the interface that is there when it is called; a
 * change of the point while the application runs has no effect on it.
 *
 * @since 1.0.0
 */
public val ApplicationInterfaces: ExtensionPoint<ApplicationInterface> =
    extensionPoint(name = "kiro.application.interface") { cardinality = Cardinality.Single }
