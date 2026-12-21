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

package com.davils.kiro.application.core.activation

import com.davils.kaddon.core.extension.Cardinality
import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint

/**
 * The handlers of the activations of an application, such as Navigation, which opens links and files, and Desktop,
 * which shows its window.
 *
 * Any number of addons extend it. Activations that come before the first handler are held, at most
 * [Limits.MAX_PENDING], and handed over once one is there.
 *
 * @since 1.0.0
 */
public val ApplicationActivations: ExtensionPoint<ActivationHandler> =
    extensionPoint(name = "kiro.application.activation") { cardinality = Cardinality.Multiple }
