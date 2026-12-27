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

package com.davils.kiro.ui.components.primitive.interaction

import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Whether Control, Alt or Meta is held with the key, which makes it a shortcut of the application or of the system.
 *
 * A control that takes plain keys leaves such an event alone, so that the shortcut arrives.
 *
 * @since 1.0.0
 */
@DavilsInternal
public val KeyEvent.isChord: Boolean get() = isCtrlPressed || isAltPressed || isMetaPressed
