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

package com.davils.kiro.ui.components.creditcard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Holds which side of a [CreditCard] shows. Create it with [rememberCreditCardState].
 *
 * @param isFlipped whether the back shows at first.
 * @since 1.0.0
 */
@Stable
public class CreditCardState(isFlipped: Boolean = false) {
    /**
     * Whether the back of the card shows; `false` shows the front.
     *
     * @since 1.0.0
     */
    public var isFlipped: Boolean by mutableStateOf(isFlipped)

    /**
     * Turns the card to its other side.
     *
     * @since 1.0.0
     */
    public fun flip() {
        isFlipped = !isFlipped
    }

    override fun toString(): String = "CreditCardState(isFlipped=$isFlipped)"
}

/**
 * Remembers the [CreditCardState] of a card.
 *
 * @param isFlipped whether the back shows at first.
 * @return the state.
 * @since 1.0.0
 */
@Composable
public fun rememberCreditCardState(isFlipped: Boolean = false): CreditCardState =
    remember { CreditCardState(isFlipped = isFlipped) }
