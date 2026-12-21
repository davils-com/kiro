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

package com.davils.kiro.ui.components.skipnav

import androidx.compose.ui.Modifier
import com.davils.kiro.ui.core.focus.focusScope

/**
 * Marks this element as the content that a [SkipNavLink] with the same [state] skips to, such as the main part of a
 * page behind its navigation.
 *
 * The element becomes a focus scope: it can hold the focus until the next element takes it, is no stop of the Tab key
 * and draws no focus ring.
 *
 * @param state the state that the link shares.
 * @return the modifier.
 * @since 1.0.0
 */
public fun Modifier.skipNavTarget(state: SkipNavState): Modifier = focusScope(state = state.scope)
