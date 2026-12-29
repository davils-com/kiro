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

#include "base/java.h"
#include "folder.h"
#include "kiro_platform_foreign_jni.h"

using kiro::entered;
using kiro::javaFrom;
using kiro::wideFrom;
using kiro::dialog::askFolder;

JNIEXPORT jstring JNICALL Java_com_davils_kiro_platform_foreign_windows_FolderLibrary_ask(JNIEnv* env, jobject /*self*/,
                                                                                          jstring title,
                                                                                          jstring start) {
    return entered(env, [&]() -> jstring {
        auto const picked = askFolder({.title = wideFrom(env, title), .start = wideFrom(env, start)});
        return picked.has_value() ? javaFrom(env, *picked) : nullptr;
    });
}
