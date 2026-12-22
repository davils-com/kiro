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

package com.davils.kiro.ui.core.accessibility

import androidx.compose.ui.Modifier
import com.davils.kiro.ui.core.accessibility.internal.AnnouncementElement

/**
 * Lets a screen reader say the text of this element when it appears and whenever it changes, without moving the focus,
 * such as for the message below a field or for a toast.
 *
 * The text goes through the [LocalAnnouncer]. Compose hands live regions to a browser only, and a browser says the
 * text an element shows, which need not be [text].
 *
 * @param text the text that is said; a blank one is not.
 * @param urgency whether the text interrupts what is being said.
 * @return the modifier.
 * @since 1.0.0
 */
public fun Modifier.announced(text: String, urgency: Urgency = Urgency.Polite): Modifier =
    this.then(AnnouncementElement(text = text, urgency = urgency))
