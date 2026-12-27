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

#include "counted.h"

#include <objbase.h>
#include <windows.h>

#include <eventtoken.h>
#include <stdexcept>
#include <string>
#include <string_view>
#include <utility>

namespace kiro {

class Broken : public std::runtime_error {
public:
    explicit Broken(HRESULT result);

    [[nodiscard]] HRESULT code() const;

private:
    HRESULT result;
};

void must(HRESULT result);

void prepare();

[[nodiscard]] std::wstring toWide(std::string_view text);

[[nodiscard]] std::string toNarrow(std::wstring_view text);

template <class Wanted, class Given> [[nodiscard]] ComPtr<Wanted> as(const ComPtr<Given>& given) {
    ComPtr<Wanted> wanted;
    must(given.As(&wanted));
    return wanted;
}

template <class Wanted, class Given> [[nodiscard]] ComPtr<Wanted> as(Given* given) {
    return as<Wanted>(ComPtr<Given>(given));
}

template <class Object, class Interface>
[[nodiscard]] std::wstring wideOf(Object* object, HRESULT (STDMETHODCALLTYPE Interface::*read)(LPWSTR*)) {
    LPWSTR text = nullptr;
    must((object->*read)(&text));
    std::wstring copy = text != nullptr ? text : L"";
    CoTaskMemFree(text);
    return copy;
}

template <class Object, class Interface>
[[nodiscard]] std::string narrowOf(Object* object, HRESULT (STDMETHODCALLTYPE Interface::*read)(LPWSTR*)) {
    return toNarrow(wideOf(object, read));
}

template <class Object, class Interface>
[[nodiscard]] bool isSet(Object* object, HRESULT (STDMETHODCALLTYPE Interface::*read)(BOOL*)) {
    BOOL value = FALSE;
    must((object->*read)(&value));
    return value != FALSE;
}

template <class Interface, bool Agile, class Function, class... Args> class Handler final : public Counted<Interface> {
public:
    explicit Handler(Function function) : function(std::move(function)) {}
    Handler(const Handler&) = delete;
    Handler(Handler&&) = delete;
    Handler& operator=(const Handler&) = delete;
    Handler& operator=(Handler&&) = delete;

    HRESULT STDMETHODCALLTYPE QueryInterface(REFIID id, void** object) override {
        if (object == nullptr) {
            return E_POINTER;
        }
        bool const isAgile = Agile && id == __uuidof(IAgileObject);
        if (!isAgile && id != __uuidof(IUnknown) && id != __uuidof(Interface)) {
            *object = nullptr;
            return E_NOINTERFACE;
        }
        *object = static_cast<Interface*>(this);
        this->AddRef();
        return S_OK;
    }

    HRESULT STDMETHODCALLTYPE Invoke(Args... args) override {
        ComPtr<Interface> const self(this);
        try {
            function(args...);
            return S_OK;
        } catch (...) {
            return E_FAIL;
        }
    }

private:
    ~Handler() override = default;

    Function function;
};

template <class Interface, bool Agile, class Declaring, class Function, class... Args>
[[nodiscard]] ComPtr<Interface> bound([[maybe_unused]] HRESULT (STDMETHODCALLTYPE Declaring::*method)(Args...),
                                      Function function) {
    return made<Handler<Interface, Agile, Function, Args...>>(std::move(function));
}

template <class Interface, class Function> [[nodiscard]] ComPtr<Interface> handle(Function function) {
    return bound<Interface, false>(&Interface::Invoke, std::move(function));
}

template <class Interface, class Function> [[nodiscard]] ComPtr<Interface> handleAnywhere(Function function) {
    return bound<Interface, true>(&Interface::Invoke, std::move(function));
}

template <class Interface, class Object, class Source, class Function>
void listen(Object* object, HRESULT (STDMETHODCALLTYPE Source::*add)(Interface*, EventRegistrationToken*),
            Function function) {
    EventRegistrationToken token{};
    must((object->*add)(handle<Interface>(std::move(function)).Get(), &token));
}

}
