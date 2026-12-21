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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle

@Composable
internal fun CardFront(
    number: String,
    holder: String,
    expiry: String,
    style: CreditCardStyle,
    network: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(style.padding),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = style.chipWidth.scaledWithText(), height = style.chipHeight.scaledWithText())
                    .surface(shape = style.chipShape, color = style.chipColor, border = style.chipBorder),
            )
            CompositionLocalProvider(
                LocalContentColor provides style.contentColor,
                LocalTextStyle provides style.valueStyle,
                content = network,
            )
        }
        Text(text = number, style = style.numberStyle, color = style.contentColor)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Captioned(caption = style.holderLabel, value = holder, style = style)
            Captioned(caption = style.expiryLabel, value = expiry, style = style)
        }
    }
}

@Composable
internal fun CardBack(securityCode: String, style: CreditCardStyle) {
    Column(modifier = Modifier.fillMaxSize()) {
        Spacer(modifier = Modifier.height(style.stripeOffset))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(style.stripeHeight.scaledWithText())
                .background(style.stripeColor),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(style.padding),
            verticalArrangement = Arrangement.spacedBy(style.labelGap),
            horizontalAlignment = Alignment.End,
        ) {
            Text(text = style.securityCodeLabel, style = style.labelStyle, color = style.labelColor)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = style.signatureHeight.scaledWithText())
                    .surface(shape = style.signatureShape, color = style.signatureColor)
                    .padding(horizontal = style.padding),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Text(text = securityCode, style = style.codeStyle, color = style.codeColor)
            }
        }
    }
}

@Composable
private fun Captioned(caption: String, value: String, style: CreditCardStyle) {
    Column(verticalArrangement = Arrangement.spacedBy(style.labelGap)) {
        Text(text = caption, style = style.labelStyle, color = style.labelColor)
        Text(text = value, style = style.valueStyle, color = style.contentColor)
    }
}
