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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.dialog
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private fun findingsOf(content: @Composable () -> Unit): List<AccessibilityFinding> {
    var findings = emptyList<AccessibilityFinding>()
    runComposeUiTest {
        setContent(content)
        waitForIdle()
        findings = accessibilityFindingsOf(onAllNodes(isRoot()).fetchSemanticsNodes())
    }
    return findings
}

private fun rulesOf(content: @Composable () -> Unit): List<AccessibilityRule> = findingsOf(content).map { it.rule }

@Composable
private fun Target(size: Int, name: String? = "name", role: Role? = Role.Button) {
    val named = Modifier.semantics { name?.let { text -> contentDescription = text } }
    Box(Modifier.size(size.dp).then(named).clickable(role = role) {})
}

private fun SemanticsPropertyReceiver.titledDialog() {
    dialog()
    paneTitle = "Settings"
}

class AccessibilityAuditTest : FunSpec({
    context("the audit") {
        test("has nothing to say about a screen that follows the rules") {
            rulesOf {
                Column {
                    Target(size = 24)
                    BasicTextField(
                        state = rememberTextFieldState(),
                        modifier = Modifier.height(24.dp).semantics { contentDescription = "E-mail" },
                    )
                    Box(Modifier.size(1.dp).semantics { titledDialog() })
                    BasicText("text")
                }
            } shouldBe emptyList()
        }

        test("finds a control without a name and one without a role") {
            rulesOf {
                Column {
                    Target(size = 30, name = null)
                    Target(size = 30, role = null)
                }
            } shouldContainExactlyInAnyOrder listOf(AccessibilityRule.NamedControl, AccessibilityRule.KnownRole)
        }

        test("finds a field without a label, even when it holds a text") {
            rulesOf {
                BasicTextField(state = rememberTextFieldState("typed"), modifier = Modifier.height(30.dp))
            } shouldBe listOf(AccessibilityRule.LabelledField)
        }

        test("takes a field that cannot be edited for a field") {
            rulesOf {
                BasicTextField(
                    state = rememberTextFieldState("fixed"),
                    modifier = Modifier.height(30.dp).semantics { contentDescription = "Key" },
                    readOnly = true,
                )
            } shouldBe emptyList()
        }

        test("finds a dialog without a title") {
            rulesOf {
                Box(Modifier.size(9.dp).semantics { dialog() })
            } shouldBe listOf(AccessibilityRule.TitledDialog)
        }

        test("finds small targets only where they are close to another one") {
            rulesOf { Target(size = 12) } shouldBe emptyList()
            rulesOf {
                Row {
                    Target(size = 12)
                    Target(size = 30)
                }
            } shouldBe listOf(AccessibilityRule.LargeTarget)
        }

        test("finds a target its place left no room for, but not one that was scrolled away") {
            rulesOf {
                Column(Modifier.height(0.dp)) { Target(size = 30) }
            } shouldBe listOf(AccessibilityRule.LargeTarget)
            rulesOf {
                Column(Modifier.height(30.dp).verticalScroll(rememberScrollState())) {
                    Target(size = 30)
                    Target(size = 30, name = null)
                }
            } shouldBe emptyList()
            rulesOf {
                Column {
                    Column(Modifier.height(36.dp).verticalScroll(rememberScrollState())) {
                        Target(size = 30)
                        Target(size = 30)
                    }
                    Target(size = 30)
                }
            } shouldBe emptyList()
        }

        test("finds a text that is cut, but not one that is scrolled") {
            val large = TextStyle(fontSize = 40.sp)
            rulesOf {
                Box(Modifier.height(10.dp)) { BasicText(text = "cut", style = large) }
            } shouldBe listOf(AccessibilityRule.UncutText)
            rulesOf {
                Box(Modifier.height(10.dp).verticalScroll(rememberScrollState())) {
                    BasicText(text = "scrolled", style = large)
                }
            } shouldBe emptyList()
        }

        test("leaves out what is disabled or hidden") {
            rulesOf {
                Column {
                    Box(Modifier.size(9.dp).clickable {}.semantics { disabled() })
                    Box(Modifier.semantics { hideFromAccessibility() }) { Target(size = 9, name = null) }
                }
            } shouldBe emptyList()
        }

        test("names the element and the criterion") {
            val finding = findingsOf {
                Box(Modifier.testTag("save")) { Target(size = 30, name = "Save", role = null) }
            }.single()

            finding.rule.criterion shouldBe "4.1.2"
            finding.element shouldBe "\"Save\""
            "$finding" shouldBe "KnownRole (WCAG 4.1.2) at \"Save\", ${finding.bounds}"
            val same = AccessibilityFinding(rule = finding.rule, element = finding.element, bounds = finding.bounds)
            finding shouldBe same
            finding.hashCode() shouldBe same.hashCode()
            val other = AccessibilityFinding(AccessibilityRule.LargeTarget, finding.element, finding.bounds)
            finding shouldNotBe other
        }
    }
})
