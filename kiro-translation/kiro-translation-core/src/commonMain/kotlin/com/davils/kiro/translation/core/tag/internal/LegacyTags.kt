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

package com.davils.kiro.translation.core.tag.internal

internal object LegacyTags {
    private val successors: Map<String, String> = mapOf(
        "art-lojban" to "jbo",
        "cel-gaulish" to "xtg",
        "en-gb-oed" to "en-GB-oxendict",
        "i-ami" to "ami",
        "i-bnn" to "bnn",
        "i-default" to "en-x-i-default",
        "i-enochian" to "und-x-i-enochian",
        "i-hak" to "hak",
        "i-klingon" to "tlh",
        "i-lux" to "lb",
        "i-mingo" to "see-x-i-mingo",
        "i-navajo" to "nv",
        "i-pwn" to "pwn",
        "i-tao" to "tao",
        "i-tay" to "tay",
        "i-tsu" to "tsu",
        "no-bok" to "nb",
        "no-nyn" to "nn",
        "sgn-be-fr" to "sfb",
        "sgn-be-nl" to "vgt",
        "sgn-br" to "bzs",
        "sgn-ch-de" to "sgg",
        "sgn-co" to "csn",
        "sgn-de" to "gsg",
        "sgn-dk" to "dsl",
        "sgn-es" to "ssp",
        "sgn-fr" to "fsl",
        "sgn-gb" to "bfi",
        "sgn-gr" to "gss",
        "sgn-ie" to "isg",
        "sgn-it" to "ise",
        "sgn-jp" to "jsl",
        "sgn-mx" to "mfs",
        "sgn-ni" to "ncs",
        "sgn-nl" to "dse",
        "sgn-no" to "nsl",
        "sgn-pt" to "psr",
        "sgn-se" to "swl",
        "sgn-us" to "ase",
        "sgn-za" to "sfs",
        "zh-guoyu" to "cmn",
        "zh-hakka" to "hak",
        "zh-min" to "nan-x-zh-min",
        "zh-min-nan" to "nan",
        "zh-xiang" to "hsn",
    )

    fun successorOf(text: String): String? = successors[text]
}
