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
package com.davils.kiro.ui.components.docking.style

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.components.texts.ComponentTexts

internal fun dockTextsOf(formats: Formats): DockTexts {
    val texts = ComponentTexts.docking
    val names = DockNames(formats)
    return DockTexts(
        close = texts.close.text(formats),
        closeOthers = texts.closeOthers.text(formats),
        closeAll = texts.closeAll.text(formats),
        splitRight = texts.splitRight.text(formats),
        splitLeft = texts.splitLeft.text(formats),
        splitDown = texts.splitDown.text(formats),
        nextGroup = texts.nextGroup.text(formats),
        toTabs = texts.toTabs.text(formats),
        toRight = texts.toRight.text(formats),
        toLeft = texts.toLeft.text(formats),
        toBottom = texts.toBottom.text(formats),
        detach = texts.detach.text(formats),
        attach = texts.attach.text(formats),
        hide = texts.hide.text(formats),
        hideIcon = texts.hideIcon.text(formats),
        icons = texts.icons.text(formats),
        tabs = texts.tabs.text(formats),
        actions = names::actions,
        closeNamed = names::close,
    )
}
