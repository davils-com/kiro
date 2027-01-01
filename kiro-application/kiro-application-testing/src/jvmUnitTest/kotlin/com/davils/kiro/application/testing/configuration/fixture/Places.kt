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

package com.davils.kiro.application.testing.configuration.fixture

import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration

private const val ID: String = "place"

internal val firstPlace: ConfigDefinition<PlaceV1> = configuration(ID)

internal val changedPlace: ConfigDefinition<Place> = configuration(ID)

internal val movedPlace: ConfigDefinition<Place> = configuration(ID) {
    version = 2
    migrate<PlaceV1, Place>(
        from = 1,
        down = { place -> PlaceV1(address = place.host) },
        up = { place -> Place(host = place.address) },
    )
}
