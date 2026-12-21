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
    id("kiro.ui-library")
    id("kiro.translations")
}

kreate {
    project {
        description = "The data views of Kiro: the data list, trees of files and of nodes, the kanban board, " +
            "the gantt chart and reference tables."
    }
}

kiroApplication {
    translations {
        packageName = "com.davils.kiro.ui.data.texts"
        bundle("data")
    }
}

dependencies {
    commonMainApi(project(":kiro-ui:kiro-ui-components"))
}
