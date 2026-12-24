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

private const val HEX: Int = 16

private const val ORDINARY: String =
    "alpha=3b1 beta=3b2 gamma=3b3 delta=3b4 epsilon=3f5 varepsilon=3b5 zeta=3b6 eta=3b7 theta=3b8 vartheta=3d1 " +
        "iota=3b9 kappa=3ba varkappa=3f0 lambda=3bb mu=3bc nu=3bd xi=3be omicron=3bf pi=3c0 varpi=3d6 rho=3c1 " +
        "varrho=3f1 sigma=3c3 varsigma=3c2 tau=3c4 upsilon=3c5 phi=3d5 varphi=3c6 chi=3c7 psi=3c8 omega=3c9 " +
        "Gamma=393 Delta=394 Theta=398 Lambda=39b Xi=39e Pi=3a0 Sigma=3a3 Upsilon=3a5 Phi=3a6 Psi=3a8 Omega=3a9 " +
        "infty=221e partial=2202 nabla=2207 hbar=210f ell=2113 wp=2118 Re=211c Im=2111 aleph=2135 beth=2136 " +
        "gimel=2137 forall=2200 exists=2203 nexists=2204 emptyset=2205 varnothing=2205 angle=2220 " +
        "measuredangle=2221 sphericalangle=2222 triangle=25b3 square=25a1 Box=25a1 blacksquare=25a0 lozenge=25ca " +
        "Diamond=25ca bigstar=2605 clubsuit=2663 diamondsuit=2662 heartsuit=2661 spadesuit=2660 flat=266d " +
        "natural=266e sharp=266f neg=ac lnot=ac top=22a4 bot=22a5 prime=2032 backprime=2035 degree=b0 dagger=2020 " +
        "ddagger=2021 S=a7 P=b6 copyright=a9 pounds=a3 imath=1d6a4 jmath=1d6a5 eth=f0 mho=2127 complement=2201 " +
        "surd=221a checkmark=2713 dots=2026 ldots=2026 cdots=22ef vdots=22ee ddots=22f1 dotsc=2026 dotsb=22ef " +
        "dotsm=22ef dotsi=22ef #=23 $=24 %=25 &=26 _=5f backslash=5c vert=7c |=2016 Vert=2016"

private const val BINARY: String =
    "pm=b1 mp=2213 times=d7 div=f7 cdot=22c5 ast=2217 star=22c6 circ=2218 bullet=2219 cap=2229 cup=222a " +
        "uplus=228e sqcap=2293 sqcup=2294 vee=2228 lor=2228 wedge=2227 land=2227 setminus=2216 smallsetminus=2216 " +
        "wr=2240 diamond=22c4 bigtriangleup=25b3 bigtriangledown=25bd triangleleft=25c3 triangleright=25b9 " +
        "oplus=2295 ominus=2296 otimes=2297 oslash=2298 odot=2299 bigcirc=25ef amalg=2a3f ltimes=22c9 rtimes=22ca " +
        "leftthreetimes=22cb rightthreetimes=22cc curlywedge=22cf curlyvee=22ce boxplus=229e boxminus=229f " +
        "boxtimes=22a0 boxdot=22a1 circledast=229b circledcirc=229a circleddash=229d dotplus=2214 intercal=22ba " +
        "barwedge=22bc veebar=22bb Cap=22d2 Cup=22d3 divideontimes=22c7"

private const val RELATION: String =
    "leq=2264 le=2264 geq=2265 ge=2265 neq=2260 ne=2260 equiv=2261 sim=223c simeq=2243 approx=2248 cong=2245 " +
        "propto=221d varpropto=221d ll=226a gg=226b lll=22d8 ggg=22d9 prec=227a succ=227b preceq=2aaf succeq=2ab0 " +
        "leqslant=2a7d geqslant=2a7e lesssim=2272 gtrsim=2273 lessgtr=2276 gtrless=2277 leqq=2266 geqq=2267 " +
        "nless=226e ngtr=226f nleq=2270 ngeq=2271 in=2208 ni=220b owns=220b notin=2209 subset=2282 supset=2283 " +
        "subseteq=2286 supseteq=2287 nsubseteq=2288 nsupseteq=2289 subsetneq=228a supsetneq=228b sqsubset=228f " +
        "sqsupset=2290 sqsubseteq=2291 sqsupseteq=2292 vdash=22a2 dashv=22a3 models=22a7 vDash=22a8 Vdash=22a9 " +
        "nvdash=22ac nvDash=22ad perp=27c2 mid=2223 nmid=2224 parallel=2225 nparallel=2226 asymp=224d doteq=2250 " +
        "triangleq=225c bowtie=22c8 smile=2323 frown=2322 between=226c pitchfork=22d4 therefore=2234 because=2235 " +
        "coloneqq=2254 eqqcolon=2255 trianglelefteq=22b4 trianglerighteq=22b5 lhd=22b2 rhd=22b3 approxeq=224a " +
        "eqsim=2242 leftarrow=2190 gets=2190 rightarrow=2192 to=2192 uparrow=2191 downarrow=2193 " +
        "leftrightarrow=2194 updownarrow=2195 Leftarrow=21d0 Rightarrow=21d2 Uparrow=21d1 Downarrow=21d3 " +
        "Leftrightarrow=21d4 Updownarrow=21d5 mapsto=21a6 longmapsto=27fc longleftarrow=27f5 longrightarrow=27f6 " +
        "longleftrightarrow=27f7 Longleftarrow=27f8 Longrightarrow=27f9 Longleftrightarrow=27fa implies=27f9 " +
        "impliedby=27f8 iff=27fa hookleftarrow=21a9 hookrightarrow=21aa leftharpoonup=21bc leftharpoondown=21bd " +
        "rightharpoonup=21c0 rightharpoondown=21c1 rightleftharpoons=21cc leftrightharpoons=21cb nearrow=2197 " +
        "searrow=2198 swarrow=2199 nwarrow=2196 nleftarrow=219a nrightarrow=219b nRightarrow=21cf nLeftarrow=21cd " +
        "nleftrightarrow=21ae rightsquigarrow=21dd leadsto=21dd twoheadrightarrow=21a0 twoheadleftarrow=219e " +
        "rightleftarrows=21c4 leftrightarrows=21c6 upuparrows=21c8 downdownarrows=21ca curvearrowleft=21b6 " +
        "curvearrowright=21b7 circlearrowleft=21ba circlearrowright=21bb"

private const val OPENING: String =
    "langle=27e8 lfloor=230a lceil=2308 lbrace=7b {=7b lbrack=5b lvert=7c lVert=2016 lgroup=27ee ulcorner=231c " +
        "llcorner=231e"

private const val CLOSING: String =
    "rangle=27e9 rfloor=230b rceil=2309 rbrace=7d }=7d rbrack=5d rvert=7c rVert=2016 rgroup=27ef urcorner=231d " +
        "lrcorner=231f"

private const val PUNCTUATION: String =
    "colon=3a"

private const val SUMS: String =
    "sum=2211 prod=220f coprod=2210 bigcup=22c3 bigcap=22c2 bigvee=22c1 bigwedge=22c0 bigoplus=2a01 " +
        "bigotimes=2a02 bigodot=2a00 biguplus=2a04 bigsqcup=2a06 int=222b iint=222c iiint=222d oint=222e " +
        "oiint=222f oiiint=2230"

private val Signs: Map<String, TexSymbol> = buildMap {
    put(key = "+", value = TexSymbol(code = '+'.code, kind = AtomKind.Binary))
    put(key = "-", value = TexSymbol(code = 0x2212, kind = AtomKind.Binary))
    put(key = "*", value = TexSymbol(code = 0x2217, kind = AtomKind.Binary))
    listOf("=", "<", ">", ":").forEach { sign ->
        put(key = sign, value = TexSymbol(code = sign.first().code, kind = AtomKind.Relation))
    }
    listOf(",", ";").forEach { sign ->
        put(key = sign, value = TexSymbol(code = sign.first().code, kind = AtomKind.Punctuation))
    }
    listOf("(", "[").forEach { sign ->
        put(key = sign, value = TexSymbol(code = sign.first().code, kind = AtomKind.Opening))
    }
    listOf(")", "]", "!", "?").forEach { sign ->
        put(key = sign, value = TexSymbol(code = sign.first().code, kind = AtomKind.Closing))
    }
}

private fun codesOf(table: String): Map<String, Int> = table.split(' ').associate { entry ->
    val name = entry.substringBeforeLast('=')
    name to entry.substringAfterLast('=').toInt(HEX)
}

private fun symbolsOf(table: String, kind: AtomKind): Map<String, TexSymbol> =
    codesOf(table).mapValues { [_, code] -> TexSymbol(code = code, kind = kind) }

internal object TexSymbols {
    val commands: Map<String, TexSymbol> = symbolsOf(table = ORDINARY, kind = AtomKind.Ordinary) +
        symbolsOf(table = BINARY, kind = AtomKind.Binary) +
        symbolsOf(table = RELATION, kind = AtomKind.Relation) +
        symbolsOf(table = OPENING, kind = AtomKind.Opening) +
        symbolsOf(table = CLOSING, kind = AtomKind.Closing) +
        symbolsOf(table = PUNCTUATION, kind = AtomKind.Punctuation)

    val sums: Map<String, Int> = codesOf(SUMS)

    fun signOf(text: String): TexSymbol? = Signs[text]
}
