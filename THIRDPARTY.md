# Third-Party Material

The published artifacts of Kiro contain the following third-party material.

| Material | Contained in | Source | License |
|---|---|---|---|
| The icons of Lucide 1.97.0, generated from their SVGs | `kiro-ui-icons` | [lucide.dev](https://lucide.dev) | ISC, see below |
| Inter | `kiro-ui-core` | [rsms/inter](https://github.com/rsms/inter) | SIL Open Font License 1.1 |
| Archivo | `kiro-ui-core` | [Omnibus-Type/Archivo](https://github.com/Omnibus-Type/Archivo) | SIL Open Font License 1.1 |
| Geist Mono | `kiro-ui-core` | [vercel/geist-font](https://github.com/vercel/geist-font) | SIL Open Font License 1.1 |
| Symbols Nerd Font Mono 3.5.1, with the icon sets named in its license file | `kiro-ui-terminal` | [ryanoasis/nerd-fonts](https://github.com/ryanoasis/nerd-fonts) | MIT, and CC BY 4.0, Apache License 2.0 and SIL Open Font License 1.1 for single icon sets |
| The outlines and measures of STIX Two Math 2.13 b171, generated from the font | `kiro-ui-math` | [stipub/stixfonts](https://github.com/stipub/stixfonts) | SIL Open Font License 1.1 |
| The static loader of the WebView2 SDK 1.0.4443.33 | The libraries for Windows of `kiro-platform-foreign` | [Microsoft.Web.WebView2](https://www.nuget.org/packages/Microsoft.Web.WebView2/1.0.4443.33) | BSD 3-Clause, see below |
| The locale data of CLDR 49.1.0, in a compact form | `kiro-translation-data`, and the languages an application generates | [unicode-org/cldr-json](https://github.com/unicode-org/cldr-json) | Unicode License v3 |
| The Language Subtag Registry of 2026-11-30 | `kiro-translation-data` | [iana.org](https://www.iana.org/assignments/language-subtag-registry) | Public domain (CC0 1.0) |

The official test suite of MessageFormat 2 of the tag `LDML48.2`, under the Unicode License v3, lies in
`kiro-translation-data/src/messageformat` with its license and is used by tests only.

The examples of the CommonMark specification 0.31.2 by John MacFarlane and of the GitHub Flavored Markdown specification,
both under CC BY-SA 4.0, lie in `kiro-ui-markdown/src/jvmUnitTest/resources/spec` with their notice and are used by tests
only.

The generated code of an application brings the license of CLDR in `META-INF/licenses/unicode-cldr.txt`.

The texts of the font licenses ship with `kiro-ui-core`, `kiro-ui-math` and `kiro-ui-terminal` in `composeResources/files/licenses`, the
license of Lucide with `kiro-ui-icons`, and that of the WebView2 SDK with `kiro-platform-foreign` and its libraries for
Windows in `META-INF/licenses/webview2.txt`. The build and the tests depend on libraries under their own licenses; the
Trivy license scan of `./gradlew check` checks them.

## Lucide

```
ISC License

Copyright (c) 2026 Lucide Icons and Contributors

Permission to use, copy, modify, and/or distribute this software for any
purpose with or without fee is hereby granted, provided that the above
copyright notice and this permission notice appear in all copies.

THE SOFTWARE IS PROVIDED "AS IS" AND THE AUTHOR DISCLAIMS ALL WARRANTIES
WITH REGARD TO THIS SOFTWARE INCLUDING ALL IMPLIED WARRANTIES OF
MERCHANTABILITY AND FITNESS. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR
ANY SPECIAL, DIRECT, INDIRECT, OR CONSEQUENTIAL DAMAGES OR ANY DAMAGES
WHATSOEVER RESULTING FROM LOSS OF USE, DATA OR PROFITS, WHETHER IN AN
ACTION OF CONTRACT, NEGLIGENCE OR OTHER TORTIOUS ACTION, ARISING OUT OF
OR IN CONNECTION WITH THE USE OR PERFORMANCE OF THIS SOFTWARE.

---

The following Lucide icons are derived from the Feather project:

airplay, alert-circle, alert-octagon, alert-triangle, aperture, arrow-down-circle, arrow-down-left, arrow-down-right, arrow-down, arrow-left-circle, arrow-left, arrow-right-circle, arrow-right, arrow-up-circle, arrow-up-left, arrow-up-right, arrow-up, at-sign, calendar, cast, check, chevron-down, chevron-left, chevron-right, chevron-up, chevrons-down, chevrons-left, chevrons-right, chevrons-up, circle, clipboard, clock, code, columns, command, compass, corner-down-left, corner-down-right, corner-left-down, corner-left-up, corner-right-down, corner-right-up, corner-up-left, corner-up-right, crosshair, database, divide-circle, divide-square, dollar-sign, download, external-link, feather, frown, hash, headphones, help-circle, info, italic, key, layout, life-buoy, link-2, link, loader, lock, log-in, log-out, maximize, meh, minimize, minimize-2, minus-circle, minus-square, minus, monitor, moon, more-horizontal, more-vertical, move, music, navigation-2, navigation, octagon, pause-circle, percent, plus-circle, plus-square, plus, power, radio, rss, search, server, share, shopping-bag, sidebar, smartphone, smile, square, table-2, tablet, target, terminal, trash-2, trash, triangle, tv, type, upload, x-circle, x-octagon, x-square, x, zoom-in, zoom-out

The MIT License (MIT) (for the icons listed above)

Copyright (c) 2013-present Cole Bemis

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## WebView2 SDK

```
Copyright (C) Microsoft Corporation. All rights reserved.

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are
met:

   * Redistributions of source code must retain the above copyright
notice, this list of conditions and the following disclaimer.
   * Redistributions in binary form must reproduce the above
copyright notice, this list of conditions and the following disclaimer
in the documentation and/or other materials provided with the
distribution.
   * The name of Microsoft Corporation, or the names of its contributors
may not be used to endorse or promote products derived from this
software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
"AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
(INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
```
