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

package com.davils.kiro.ui.diagram.speech

import com.davils.kiro.ui.diagram.fixture.SpokenTags
import com.davils.kiro.ui.diagram.fixture.lines
import com.davils.kiro.ui.diagram.fixture.spoken
import com.davils.kiro.ui.diagram.fixture.themeOf
import com.davils.kiro.ui.diagram.speech.internal.DiagramSpeech
import com.davils.kiro.ui.diagram.view.DiagramParser
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

private const val HEAD: String = "graph TD"
private const val SEQUENCE: String = "sequenceDiagram"
private const val LONG: Int = 500
private const val SHORT: Int = 120

class DiagramSpeechTest : FunSpec({
    test("says a flowchart link by link, with groups first and lonely nodes") {
        val source = lines(
            HEAD,
            "subgraph Plant",
            "A[Pump] -- opens --> B[Valve<br>B]",
            "end",
            "B <--> C{ }",
            "C <--- D[Log]",
            "A ~~~ D",
            "E[Alone]",
        )
        spoken(source) shouldBe "Flowchart. Plant contains Pump, Valve B. Alone. Pump to Valve B: opens. " +
            "Valve B to Choice and back. Log to Choice"
    }

    test("says states with their start and end") {
        spoken(lines("stateDiagram-v2", "[*] --> A", "A --> [*]", "state f <<fork>>")) shouldBe
            "State diagram. Fork. Start to A. A to End"
    }

    test("says a sequence step by step") {
        val source = lines(
            SEQUENCE,
            "title Start",
            "A->>+B: Open",
            "B->>A:",
            "loop often",
            "Note over A,B: Wait",
            "end",
            "alt a",
            "else b",
            "end",
            "rect red",
            "end",
        )
        spoken(source) shouldBe "Sequence diagram. Start. A to B: Open. B to A. Loop, often. Note at A, B: Wait. " +
            "End of Loop. Alternative, a. Otherwise, b. End of Alternative"
        spoken(lines(SEQUENCE, "participant A", "participant B")) shouldBe "Sequence diagram. A. B"
    }

    test("says a long name in full once and shortened from then on") {
        val name = "n".repeat(LONG)
        val short = "n".repeat(SHORT) + "\u2026"
        spoken(lines(HEAD, "A[$name] --> B", "B --> A", "A --> C")) shouldBe
            "Flowchart. $name to B. B to $short. $short to C"
        spoken(lines(SEQUENCE, "participant A as $name", "A->>B: a", "Note over A,B: b")) shouldBe
            "Sequence diagram. $name to B: a. Note at $short, B: b"
    }

    test("says the slices of a pie with their share") {
        spoken(lines("pie", "\"a\" : 1", "\"b\" : 3")) shouldBe "Pie chart. a, 25%. b, 75%"
        spoken(lines("pie showData", "\"a\" : 1", "\"b\" : 3")) shouldBe "Pie chart. a: 1, 25%. b: 3, 75%"
    }

    test("says the description of the text instead of the links") {
        spoken(lines(HEAD, "accDescr: The way of an alarm", "A --> B")) shouldBe
            "Flowchart. The way of an alarm"
    }

    test("speaks every language") {
        spoken(source = "graph TD\nA -->|ja| B", tag = "de") shouldBe "Flussdiagramm. A nach B: ja"
        val diagram = checkNotNull(DiagramParser.parse("graph TD\nA --> B").getOrNull())
        val texts = SpokenTags.map { tag -> DiagramSpeech(themeOf(tag).formats).of(diagram) }
        texts.toSet() shouldHaveSize SpokenTags.size
    }
})
