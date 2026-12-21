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
        description = "The assistant views of Kiro: the chat and its composer, reasoning, plans, tasks and tool calls, sources and citations, " +
            "artifacts, the canvas, the context meter, the persona and the pickers of models, voices and microphones."
    }
}

kiroApplication {
    translations {
        packageName = "com.davils.kiro.ui.ai.texts"
        bundle("ai")
    }
}

dependencies {
    commonMainApi(project(":kiro-ui:kiro-ui-components"))
}
