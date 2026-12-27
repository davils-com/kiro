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
package com.davils.kiro.application.addon.secret.fixture

import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.krypt.core.SecretBytes
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.encodeToByteString
import kotlinx.io.bytestring.hexToByteString

private const val VAULT: String =
    "4b49525601892c7eff0df47d60bd4b51c59f3565ca030000001030350ab65e06c658dc68977a96989cfc000000000000" +
        "00020000008f30818c0201010c0a6b69726f2d7661756c74047bed18e2d48d61cbdd70a4745827911e33ae0bd10880c7" +
        "045e707ca1b92a96973096f70fd62b3431423017087bc39a1a350851f51b80d9bc01a2e06c79e25093d5a667239fdca7" +
        "ec5fe91a484bf9646bad6f6185bfacacd82a0f75c1535c8d30a43fa43f13e573f47374501c7b0d892232ff1952dec1e1" +
        "10913030e60000009e016e677d35475839f236ed1ecaec506034927b2f44b429c79c3c54c12937a41892ad3f9ac14de5" +
        "2af8a32925e1c84a098d6b7451b2331ee6922b78d2182b513d3244526ffe87d858b2f247a0f0906b0bb10fe464517ea9" +
        "2d4df652e34f24a3cbf72760c745b237c0c199ef2b35d4bafb62a0b61e702cfc3b34c6daa3d556a12746653a8edaca4e" +
        "959aa8cae04ee738aafcdb198532e75872f4be2879caf70000000164dac674f60b9218bfda46dbc51969010000002b01" +
        "6e677d35475839f236bdecc3c76cf60960fc196d6b534999051ec4f747e66b156fbebdab157e830bafa0"

private const val WEAK: String =
    "4b49525601479085d92f3bf532b27061c1e80cc408010000002444ae5985971e548ecabb99f4f0524b92d9a4288c6500" +
        "0f5c9f9a5f13d955267200124f8000000000000000020000008f30818c0201010c0a6b69726f2d7661756c74047be604" +
        "fc4bc546eb89cbcaa6192510a4b5a402e2752f96bdb5b918a20e873653ff63d98398892a8a6f0acd5e3eff91aefe060d" +
        "76f161fe109f0ee4ed5d09f7aae9fb64a275c8135f18b2d9d2835126f10001a368960bbba57b8e49729eb7cacae36d12" +
        "ca60acd5c6cbb56ec37275167b2bc3011aeee6db9ef215f72f0000009e01d59296ad8b426f7807e0b5246c56a514f656" +
        "aa394ff677a46926df0d11c0bc075fd1ed91bb2159446794e1865c5e2682c06337502b17c8a1ff0272c494e5fd8acf3b" +
        "3101aa9934361245305941f7f35866664526150dfed1ae19f4cc53c984186e70302c3d80623de4d1a1d191979ea0bce3" +
        "dce7694705c0127b043764ebae17bbfebdba1b8df624616d0eaa5ae9a14c4157041fb4e3ddb5a138e4f1040000000150" +
        "157f0833d7fe75034a630fca0d41a00000002b01d59296ad8b426f78c3af32a576b52712d8081cc007c277c2bd7e3bb4" +
        "bb001c15e867a7fa3706b1b85354"

private const val KEY: String =
    "30350ab65e06c658dc68977a96989cfc202aca666b6a1ce5fe3a0070832dfad5c128dd20f292717d35e8bbe1456cada6"

private const val REVISION: String =
    "892c7eff0df47d60bd4b51c59f3565ca0000000000000002"

internal object FirstFormat {
    const val PASSPHRASE: String = "correct horse battery"

    const val TEXT: String = "former"

    val vault: ByteString = VAULT.hexToByteString()

    val passphraseVault: ByteString = WEAK.hexToByteString()

    val entries: Map<KeychainEntry, String> = mapOf(
        KeychainEntry(service = "kiro.studio", account = "vault-key") to KEY,
        KeychainEntry(service = "kiro.studio", account = "vault-revision") to REVISION,
    )

    private val trail: List<String> = listOf(
        "2026-12-25T21:55:55.833450Z keyset.generate 6e677d35475839f2 Succeeded 230fa05ce48b75a1946" +
            "33c57c47936311c6afb73e458a7ce5d4f48e8c06fad9a0f46e2ce2703749041bfce864e595eea",
        "2026-12-25T21:55:55.891017Z vault.open vault Succeeded 9540338cf5e8a79337335f3668c7be18420" +
            "9187b65a9a4d529fd9ed23736e6183cae7f6da7c2adadb5511557b0e41dc6",
        "2026-12-25T21:55:55.925165Z secret.write database/password Succeeded 5672b38de09911a5d759e" +
            "2b469d4c6329b3ca9f827211c57e44af764831031d274c3a9de46fe8efadd34e4fe78251094",
        "2026-12-25T21:55:55.943603Z vault.lock vault Succeeded 918564a3a38f76b5a9c0cb53176f8ca359f" +
            "2f9fd5c4319a4fc7237257f1b8ba8612b163383e2f3bd963deefb1c1a7dc5",
        "2026-12-25T21:55:55.947971Z audit.seal d36beee90584a90f6f2fb1d56311c20814bd9ae44c52aef8389" +
            "51479b5b066d5eed7a861a424815c52361dd33551eeff Succeeded 04bbdd37eb099542acffdcc010540330db" +
            "9346a2877c54480cc6e1d8cc5fcc37c8ad18e83bee35a22e2be370c05435c3",
    )

    val audit: ByteString
        get() {
            val text = trail.joinToString(separator = "\n", postfix = "\n")
            return text.encodeToByteString()
        }

    fun keychain(power: Power = Power()): MemoryKeychain {
        val keychain = MemoryKeychain(power = power)
        entries.forEach { [entry, value] ->
            keychain.kept[entry] = SecretBytes.copyOf(value.hexToByteArray())
        }
        return keychain
    }
}
