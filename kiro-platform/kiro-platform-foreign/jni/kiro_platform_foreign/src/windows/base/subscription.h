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

#include <atomic>
#include <functional>
#include <memory>
#include <utility>

namespace kiro {

class Subscription {
public:
    template <class Interface, class Source, class Function>
    Subscription(ComPtr<Source> source, HRESULT (STDMETHODCALLTYPE Source::*add)(Interface*, EventRegistrationToken*),
                 HRESULT (STDMETHODCALLTYPE Source::*remove)(EventRegistrationToken), Function function) {
        auto const isOpen = std::make_shared<std::atomic<bool>>(true);
        auto const handler = handleAnywhere<Interface>([isOpen, function = std::move(function)](auto... args) {
            if (*isOpen) {
                function(args...);
            }
        });
        EventRegistrationToken token{};
        must((source.Get()->*add)(handler.Get(), &token));
        leave = [source = std::move(source), remove, token, isOpen] {
            *isOpen = false;
            static_cast<void>((source.Get()->*remove)(token));
        };
    }
    Subscription(const Subscription&) = delete;
    Subscription(Subscription&&) = delete;
    Subscription& operator=(const Subscription&) = delete;
    Subscription& operator=(Subscription&&) = delete;
    ~Subscription() {
        leave();
    }

private:
    std::function<void()> leave;
};

}
