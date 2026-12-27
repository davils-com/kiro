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

#include "com.h"

#include <cstdint>
#include <format>

namespace kiro {

namespace {

int lengthOf(std::size_t size) {
    return static_cast<int>(size);
}

}

Broken::Broken(HRESULT result)
    : std::runtime_error(std::format("Windows failed with {:#010x}", static_cast<std::uint32_t>(result))),
      result(result) {}

HRESULT Broken::code() const {
    return result;
}

void must(HRESULT result) {
    if (FAILED(result)) {
        throw Broken(result);
    }
}

void prepare() {
    static bool const isKept = [] {
        CO_MTA_USAGE_COOKIE cookie = nullptr;
        must(CoIncrementMTAUsage(&cookie));
        return cookie != nullptr;
    }();
    static_cast<void>(isKept);
}

std::wstring toWide(std::string_view text) {
    if (text.empty()) {
        return {};
    }
    int const count =
        MultiByteToWideChar(CP_UTF8, MB_ERR_INVALID_CHARS, &text.front(), lengthOf(text.size()), nullptr, 0);
    if (count <= 0) {
        throw Broken(E_INVALIDARG);
    }
    std::wstring wide(static_cast<std::size_t>(count), L'\0');
    MultiByteToWideChar(CP_UTF8, MB_ERR_INVALID_CHARS, &text.front(), lengthOf(text.size()), wide.data(), count);
    return wide;
}

std::string toNarrow(std::wstring_view text) {
    if (text.empty()) {
        return {};
    }
    int const count =
        WideCharToMultiByte(CP_UTF8, 0, &text.front(), lengthOf(text.size()), nullptr, 0, nullptr, nullptr);
    if (count <= 0) {
        throw Broken(E_INVALIDARG);
    }
    std::string narrow(static_cast<std::size_t>(count), '\0');
    WideCharToMultiByte(CP_UTF8, 0, &text.front(), lengthOf(text.size()), narrow.data(), count, nullptr, nullptr);
    return narrow;
}

}
