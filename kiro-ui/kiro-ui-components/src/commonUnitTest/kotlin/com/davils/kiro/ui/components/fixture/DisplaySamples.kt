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

package com.davils.kiro.ui.components.fixture

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.anatomy.AnatomyPart
import com.davils.kiro.ui.components.anatomy.AnatomyStyles
import com.davils.kiro.ui.components.anatomy.AnatomyVariant
import com.davils.kiro.ui.components.announcement.AnnouncementStyles
import com.davils.kiro.ui.components.announcement.AnnouncementVariant
import com.davils.kiro.ui.components.creditcard.CreditCardStyles
import com.davils.kiro.ui.components.floating.FloatingStyles
import com.davils.kiro.ui.components.guides.GuidesStyles
import com.davils.kiro.ui.components.linkoverlay.LinkBoxStyles
import com.davils.kiro.ui.components.prose.ProseStyles
import com.davils.kiro.ui.components.skipnav.SkipNavStyles
import com.davils.kiro.ui.core.Theme

internal fun displaySamples(): List<ValueSample> {
    val theme = Theme.light()
    return documentationSamples(theme) + layoutSamples(theme) + contentSamples(theme)
}

private fun documentationSamples(theme: Theme): List<ValueSample> {
    val anatomy = AnatomyStyles.Default.resolve(theme, AnatomyVariant.Elbow)
    val part = AnatomyPart(key = "icon", label = "Icon")
    val guides = GuidesStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "AnatomyStyle",
            value = anatomy,
            copy = anatomy.copy(),
            changed = anatomy.copy(lineColor = Color.Red),
        ),
        ValueSample(name = "AnatomyPart", value = part, copy = part.copy(), changed = part.copy(label = "Mark")),
        ValueSample(name = "GuidesStyle", value = guides, copy = guides.copy(), changed = guides.copy(columns = 2)),
    )
}

private fun layoutSamples(theme: Theme): List<ValueSample> {
    val floating = FloatingStyles.Default.resolve(theme)
    val box = LinkBoxStyles.Default.resolve(theme)
    val skip = SkipNavStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "FloatingStyle",
            value = floating,
            copy = floating.copy(),
            changed = floating.copy(offsetX = 2.dp),
        ),
        ValueSample(name = "LinkBoxStyle", value = box, copy = box.copy(), changed = box.copy(linkColor = Color.Red)),
        ValueSample(name = "SkipNavStyle", value = skip, copy = skip.copy(), changed = skip.copy(label = "Skip")),
    )
}

private fun contentSamples(theme: Theme): List<ValueSample> {
    val announcement = AnnouncementStyles.Default.resolve(theme, AnnouncementVariant.Default)
    val card = CreditCardStyles.Default.resolve(theme)
    val prose = ProseStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "AnnouncementStyle",
            value = announcement,
            copy = announcement.copy(),
            changed = announcement.copy(tagColor = Color.Red),
        ),
        ValueSample(name = "CreditCardStyle", value = card, copy = card.copy(), changed = card.copy(label = "Card")),
        ValueSample(
            name = "ProseStyle",
            value = prose,
            copy = prose.copy(),
            changed = prose.copy(ruleColor = Color.Red),
        ),
    )
}
