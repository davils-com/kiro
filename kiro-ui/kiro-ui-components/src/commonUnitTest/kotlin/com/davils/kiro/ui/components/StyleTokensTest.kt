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

package com.davils.kiro.ui.components

import com.davils.kiro.ui.components.attachment.AttachmentSize
import com.davils.kiro.ui.components.attachment.AttachmentStyles
import com.davils.kiro.ui.components.command.CommandStyles
import com.davils.kiro.ui.components.contextmenu.ContextMenuStyles
import com.davils.kiro.ui.components.menu.MenuStyleKey
import com.davils.kiro.ui.components.menu.MenuStyles
import com.davils.kiro.ui.components.toast.ToastStyles
import com.davils.kiro.ui.components.tooltip.TooltipStyles
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.Spacing
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.ComponentStyles
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val light: Theme = Theme.light()
private val wide: Theme = light.copy(spacing = Spacing(unit = light.spacing.unit * 2))

class StyleTokensTest : FunSpec({
    test("the lines of a menu and of a command list are as thick as the thin border") {
        MenuStyles.Default.resolve(light).separatorThickness shouldBe light.borders.thin
        CommandStyles.Default.resolve(light).separatorThickness shouldBe light.borders.thin
    }

    test("the parts of an attachment follow the spacing of the theme") {
        val style = AttachmentStyles.Default.resolve(theme = wide, size = AttachmentSize.Default)
        style.verticalIconSize shouldBe wide.spacing(steps = 6f)
        style.verticalContentInset shouldBe wide.spacing(steps = 1f)
        style.descriptionGap shouldBe wide.spacing(steps = 0.5f)
        style.actionGap shouldBe wide.spacing(steps = 1f)
        style.groupPadding shouldBe wide.spacing(steps = 1f)
    }

    test("the arrow of a tooltip and the close button of a toast follow the spacing of the theme") {
        TooltipStyles.Default.resolve(wide).arrowInset shouldBe wide.spacing(steps = 0.5f)
        ToastStyles.Default.resolve(wide).closeInset shouldBe wide.spacing(steps = 1f)
    }

    test("a context menu follows the menu of the theme and is never narrower than its own width") {
        val base = MenuStyles.Default.resolve(light)
        val narrow = themed(MenuStyles { _ -> base.copy(minWidth = light.spacing(steps = 10f)) })
        val broad = themed(MenuStyles { _ -> base.copy(minWidth = light.spacing(steps = 50f)) })
        ContextMenuStyles.Default.resolve(narrow).minWidth shouldBe light.spacing(steps = 36f)
        ContextMenuStyles.Default.resolve(broad).minWidth shouldBe light.spacing(steps = 50f)
        ContextMenuStyles.Default.resolve(broad).menu shouldBe base.copy(minWidth = light.spacing(steps = 50f))
    }
})

private fun themed(styles: MenuStyles): Theme =
    light.copy(components = ComponentStyles.Default.with(MenuStyleKey) { _, _ -> styles })
