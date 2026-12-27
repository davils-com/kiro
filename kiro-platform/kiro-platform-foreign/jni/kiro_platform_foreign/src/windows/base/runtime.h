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

#pragma once

#include "com.h"

#include <memory>
#include <roapi.h>
#include <span>
#include <string>
#include <string_view>
#include <winstring.h>

namespace kiro {

struct TextCloser {
    void operator()(HSTRING text) const {
        WindowsDeleteString(text);
    }
};

using Text = std::unique_ptr<HSTRING__, TextCloser>;

[[nodiscard]] Text textOf(std::wstring_view characters);

[[nodiscard]] Text nameOf(std::span<const wchar_t> literal);

[[nodiscard]] std::wstring wideOf(HSTRING text);

template <class Object, class Interface>
[[nodiscard]] std::wstring readFrom(Object* object, HRESULT (STDMETHODCALLTYPE Interface::*read)(HSTRING*)) {
    HSTRING text = nullptr;
    must((object->*read)(&text));
    return wideOf(Text(text).get());
}

template <class Interface> [[nodiscard]] ComPtr<Interface> factoryOf(std::span<const wchar_t> name) {
    ComPtr<Interface> factory;
    must(RoGetActivationFactory(nameOf(name).get(), IID_PPV_ARGS(&factory)));
    return factory;
}

template <class Interface> [[nodiscard]] ComPtr<Interface> instanceOf(std::span<const wchar_t> name) {
    ComPtr<IInspectable> made;
    must(RoActivateInstance(nameOf(name).get(), &made));
    return as<Interface>(made);
}

}
