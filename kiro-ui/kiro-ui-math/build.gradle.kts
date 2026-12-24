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

plugins {
    id("kiro.glyphs")
    id("kiro.translations")
}

kreate {
    project {
        description = "The formulas of Kiro: the mathematics of LaTeX typeset by the rules of TeX, spoken in words, and the " +
            "extension that shows them in Markdown."
    }
}

kiroApplication {
    translations {
        packageName = "com.davils.kiro.ui.math.texts"
        bundle("math")
    }
}

kotlin {
    sourceSets.matching { sources -> sources.name == "jvmUnitTest" }.configureEach {
        resources.srcDir("src/commonMain/font")
    }
}

dependencies {
    commonMainApi(project(":kiro-ui:kiro-ui-markdown"))
}
