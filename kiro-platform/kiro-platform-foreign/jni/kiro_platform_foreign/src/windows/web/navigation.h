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

#include "base/com.h"
#include "line.h"

#include <WebView2.h>
#include <cstdint>
#include <unordered_set>
#include <vector>

namespace kiro::web {

class Navigation {
public:
    explicit Navigation(Line& line);

    void connect(ICoreWebView2* page);
    void clear();

private:
    void onStart(ICoreWebView2NavigationStartingEventArgs* args, Stage stage);
    void onEnd(ICoreWebView2NavigationCompletedEventArgs* args);
    void onWindow(ICoreWebView2NewWindowRequestedEventArgs* args);
    void onDownload(ICoreWebView2DownloadStartingEventArgs* args);
    void onProcess(ICoreWebView2ProcessFailedEventArgs* args);
    void connectGuards(ICoreWebView2* page);
    void onSource(ICoreWebView2SourceChangedEventArgs* args);
    void onContent();
    void onRead();
    void letWindowsGo();
    void tellPlace(Event event);
    void tellTitle();
    void tellHistory();
    void tellProgress(bool isLoading, double progress);

    Line& line;
    ComPtr<ICoreWebView2> view;
    std::uint64_t current = 0;
    std::unordered_set<std::uint64_t> refused;
    std::vector<ComPtr<ICoreWebView2Deferral>> windows;
    bool isOffered = false;
    bool isMoved = false;
};

}
