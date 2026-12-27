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

package com.davils.kiro.application.addon.config

import com.davils.kiro.application.addon.config.internal.LiveConfigs
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Reads every open configuration that follows its texts again, those that addons contributed or that a part of Kiro
 * declared among them, such as once the place of their secrets opened.
 *
 * A text of the user that was held back because it could not be applied gets another try. One that still cannot be
 * applied keeps the last good values, which the health tells, and never keeps the others from being read. A
 * configuration that does not follow its texts keeps its values until the next start.
 *
 * @receiver the configurations of the application; those of another implementation are left as they are.
 * @since 1.0.0
 */
@DavilsInternal
public suspend fun Configs.reloadAll() {
    val _ = (this as? LiveConfigs)?.reload()
}
