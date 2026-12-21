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

package com.davils.kiro.ui.components.tour

import androidx.compose.ui.Modifier

/**
 * Marks this element as the target of the steps of a tour with the same key: while such a step is shown, the tour
 * leaves the element undimmed and opens its panel beside it.
 *
 * @param state the state of the tour.
 * @param key the key of the target, as a [TourStep] names it.
 * @return the modifier.
 * @since 1.0.0
 */
public fun Modifier.tourTarget(state: TourState, key: String): Modifier =
    this.then(TourTargetElement(state = state, key = key))
