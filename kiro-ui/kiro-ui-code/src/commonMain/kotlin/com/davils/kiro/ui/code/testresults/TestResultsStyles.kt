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

package com.davils.kiro.ui.code.testresults

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.code.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [TestResultsStyle] of [TestResults] for a theme.
 *
 * Register your own under [TestResultsStyleKey] in the component styles of a theme to change every test results view.
 *
 * @since 1.0.0
 */
public fun interface TestResultsStyles {
    /**
     * Returns the style of a test results view.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a test results view.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TestResultsStyle

    /**
     * Holds the default test results view styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default test results styles: a raised card with a hairline border, the outcomes in the status colors, a
         * flat bar of their shares, failures in the critical color with their stack trace in the monospaced font and
         * texts in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: TestResultsStyles = TestResultsStyles(::defaultTestResultsStyle)
    }
}

/**
 * The key of the test results view styles in the component styles of a theme, named `test-results`.
 *
 * @since 1.0.0
 */
public val TestResultsStyleKey: StyleKey<TestResultsStyles> = StyleKey(
    name = "test-results",
) { _ -> TestResultsStyles.Default }

/**
 * Returns the test results view style of the current theme.
 *
 * @return the style that the [TestResultsStyles] registered under [TestResultsStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun testResultsStyle(): TestResultsStyle = TestResultsStyleKey.current.resolve(theme)
