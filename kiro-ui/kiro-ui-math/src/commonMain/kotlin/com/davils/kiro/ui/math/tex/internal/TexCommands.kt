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

package com.davils.kiro.ui.math.tex.internal

private const val EIGHTEENTH: Float = 1f / 18f

internal object TexCommands {
    val functions: Set<String> = setOf(
        "arccos",
        "arcsin",
        "arctan",
        "arg",
        "cos",
        "cosh",
        "cot",
        "coth",
        "csc",
        "deg",
        "dim",
        "exp",
        "hom",
        "ker",
        "lg",
        "ln",
        "log",
        "sec",
        "sin",
        "sinh",
        "tan",
        "tanh",
    )

    val limits: Map<String, String> = mapOf(
        "det" to "det",
        "gcd" to "gcd",
        "inf" to "inf",
        "lim" to "lim",
        "liminf" to "lim inf",
        "limsup" to "lim sup",
        "max" to "max",
        "min" to "min",
        "Pr" to "Pr",
        "sup" to "sup",
        "argmax" to "arg max",
        "argmin" to "arg min",
    )

    val alphabets: Map<String, MathAlphabet> = mapOf(
        "mathrm" to MathAlphabet.Roman,
        "mathup" to MathAlphabet.Roman,
        "mathit" to MathAlphabet.Italic,
        "mathnormal" to MathAlphabet.Italic,
        "mathbf" to MathAlphabet.Bold,
        "boldsymbol" to MathAlphabet.BoldItalic,
        "bm" to MathAlphabet.BoldItalic,
        "mathbb" to MathAlphabet.DoubleStruck,
        "mathcal" to MathAlphabet.Script,
        "mathscr" to MathAlphabet.Script,
        "mathfrak" to MathAlphabet.Fraktur,
        "mathsf" to MathAlphabet.SansSerif,
        "mathtt" to MathAlphabet.Monospace,
    )

    val accents: Map<String, Int> = mapOf(
        "hat" to 0x302,
        "check" to 0x30C,
        "tilde" to 0x303,
        "acute" to 0x301,
        "grave" to 0x300,
        "dot" to 0x307,
        "ddot" to 0x308,
        "breve" to 0x306,
        "bar" to 0x304,
        "vec" to 0x20D7,
        "mathring" to 0x30A,
    )

    val wideAccents: Map<String, Int> = mapOf(
        "widehat" to 0x302,
        "widetilde" to 0x303,
        "overrightarrow" to 0x20D7,
        "overleftarrow" to 0x20D6,
    )

    val spaces: Map<String, Float> = mapOf(
        "," to 3 * EIGHTEENTH,
        "thinspace" to 3 * EIGHTEENTH,
        ":" to 4 * EIGHTEENTH,
        ">" to 4 * EIGHTEENTH,
        "medspace" to 4 * EIGHTEENTH,
        ";" to 5 * EIGHTEENTH,
        "thickspace" to 5 * EIGHTEENTH,
        "!" to -3 * EIGHTEENTH,
        "negthinspace" to -3 * EIGHTEENTH,
        " " to 0.25f,
        "\n" to 0.25f,
        "enspace" to 0.5f,
        "quad" to 1f,
        "qquad" to 2f,
    )

    val levels: Map<String, MathLevel> = mapOf(
        "displaystyle" to MathLevel.Display,
        "textstyle" to MathLevel.Text,
        "scriptstyle" to MathLevel.Script,
        "scriptscriptstyle" to MathLevel.SmallScript,
    )

    val sizes: Map<String, Float> = mapOf("big" to 1.2f, "Big" to 1.8f, "bigg" to 2.4f, "Bigg" to 3f)

    val words: Set<String> = setOf("text", "textrm", "textnormal", "textbf", "textit", "mbox")

    val fractions: Map<String, MathLevel?> = mapOf(
        "frac" to null,
        "dfrac" to MathLevel.Display,
        "tfrac" to MathLevel.Text,
        "cfrac" to MathLevel.Display,
    )

    val binomials: Map<String, MathLevel?> = mapOf(
        "binom" to null,
        "dbinom" to MathLevel.Display,
        "tbinom" to MathLevel.Text,
    )
}
