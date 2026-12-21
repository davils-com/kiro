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

package com.davils.kiro.ui.components.passwordinput

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.inputgroup.InputGroup
import com.davils.kiro.ui.components.inputgroup.InputGroupAlign
import com.davils.kiro.ui.components.inputgroup.InputGroupButton
import com.davils.kiro.ui.components.inputgroup.InputGroupButtonSize
import com.davils.kiro.ui.components.inputgroup.InputGroupButtonStyleKey
import com.davils.kiro.ui.components.inputgroup.InputGroupStyleKey
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Eye
import com.davils.kiro.ui.icons.lucide.EyeOff
import com.davils.kiro.ui.icons.lucide.Lucide

/**
 * A field for a password, with a button that shows what was typed and hides it again.
 *
 * The characters are hidden until the button is pressed. The button is named after what it does next, so a screen
 * reader says "Show password" or "Hide password", and pressing it leaves the focus where it is. Its icons, labels and
 * look come from the style; for another button compose an input group with a [PasswordInputToggle] of your own.
 *
 * @param value the password.
 * @param onValueChange called with the new password when it is edited.
 * @param modifier the modifier of the field.
 * @param placeholder the text shown while the field is empty, or `null` for none.
 * @param enabled whether the field can be edited and the button pressed.
 * @param isInvalid whether the field shows the invalid state.
 * @param visibility whether the password is shown, remembered by default.
 * @param style the look and the texts of the field.
 * @since 1.0.0
 */
@Composable
public fun PasswordInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    isInvalid: Boolean = false,
    visibility: PasswordVisibility = rememberPasswordVisibility(),
    style: PasswordInputStyle = passwordInputStyle(),
) {
    val options = InputOptions(
        isSecure = !visibility.isVisible,
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password),
    )
    InputGroup(modifier = modifier, enabled = enabled, isInvalid = isInvalid, style = style.group) {
        input(value = value, onValueChange = onValueChange, placeholder = placeholder, options = options)
        addon(align = InputGroupAlign.InlineEnd) {
            PasswordInputToggle(visibility = visibility, enabled = enabled, style = style)
        }
    }
}

/**
 * The button of a [PasswordInput] that shows a hidden password and hides a shown one.
 *
 * @param visibility the visibility the button switches.
 * @param modifier the modifier of the button.
 * @param enabled whether the button can be pressed.
 * @param style the style that gives the look, the icons and the spoken labels of the button.
 * @since 1.0.0
 */
@Composable
public fun PasswordInputToggle(
    visibility: PasswordVisibility,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: PasswordInputStyle = passwordInputStyle(),
) {
    val label = style.hideLabel.takeIf { visibility.isVisible } ?: style.showLabel
    val icon = style.hideIcon.takeIf { visibility.isVisible } ?: style.showIcon
    InputGroupButton(
        onClick = visibility::toggle,
        modifier = modifier.semantics { contentDescription = label },
        size = InputGroupButtonSize.IconXs,
        enabled = enabled,
        style = style.toggle,
    ) {
        Icon(icon = icon, placement = IconPlacement.Inline)
    }
}

internal fun defaultPasswordInputStyle(theme: Theme): PasswordInputStyle {
    val groups = theme.components.resolve(InputGroupStyleKey, theme)
    val buttons = theme.components.resolve(InputGroupButtonStyleKey, theme)
    return PasswordInputStyle(
        group = groups.resolve(theme),
        toggle = buttons.resolve(theme, ButtonVariant.Ghost, InputGroupButtonSize.IconXs),
        showIcon = Lucide.Eye,
        hideIcon = Lucide.EyeOff,
        showLabel = ComponentTexts.passwordInput.show.text(theme.formats),
        hideLabel = ComponentTexts.passwordInput.hide.text(theme.formats),
    )
}
