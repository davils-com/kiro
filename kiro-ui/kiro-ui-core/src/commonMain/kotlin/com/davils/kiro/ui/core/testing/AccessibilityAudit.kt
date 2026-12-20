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

package com.davils.kiro.ui.core.testing

import androidx.compose.ui.semantics.SemanticsNode
import com.davils.kiro.ui.core.testing.internal.SemanticsAudit

/**
 * Checks what is on the screen against every [AccessibilityRule], in a test.
 *
 * ```kotlin
 * val roots = onAllNodes(isRoot()).fetchSemanticsNodes()
 * accessibilityFindingsOf(roots) shouldBe emptyList()
 * ```
 *
 * It finds what a program can find: that a name is missing, not that it is a good one. Colors are not checked.
 *
 * @param roots the roots of the window and of its popups.
 * @return every finding, none for a screen that follows the rules.
 * @since 1.0.0
 */
public fun accessibilityFindingsOf(roots: Iterable<SemanticsNode>): List<AccessibilityFinding> {
    val windows = roots.mapNotNullTo(LinkedHashSet(), SemanticsNode::root)
    return windows.flatMap { window -> SemanticsAudit(window).findings() }
}
