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

package com.davils.kiro.ui.effects.tiltcard

import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.card.CardScope

/**
 * The scope of the content of a [TiltCard]: the scope of a card, and a modifier that lifts a part above the card.
 *
 * @since 1.0.0
 */
@Stable
public interface TiltCardScope : CardScope {
    /**
     * Lifts this part above the card by [depth]: while the card tilts, the part moves towards the pointer by up to
     * that distance, so that it seems to float above the card.
     *
     * @param depth how high the part floats.
     * @return this modifier, followed by the lift.
     * @since 1.0.0
     */
    public fun Modifier.lift(depth: Dp): Modifier
}
