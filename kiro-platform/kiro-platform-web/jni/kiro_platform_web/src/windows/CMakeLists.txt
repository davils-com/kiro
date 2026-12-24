#
# Copyright 2026 Davils
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#


enable_language(CXX)
include("${PROJECT_SOURCE_DIR}/cmake/HardeningWindows.cmake")

find_package(JNI REQUIRED)
find_path(KIRO_WEBVIEW2 WebView2.h PATHS ${KREATE_JNI_INCLUDE_DIRS} NO_DEFAULT_PATH REQUIRED)

set(kiro_webview2_architecture x64)
if(CMAKE_CXX_COMPILER_ARCHITECTURE_ID STREQUAL "ARM64")
    set(kiro_webview2_architecture arm64)
endif()

add_library(kiro_platform_web SHARED
    ${PROJECT_SOURCE_DIR}/src/kiro_platform_web.cpp
    browser.cpp
    com.cpp
    content.cpp
    folder.cpp
    line.cpp
    mailbox.cpp
    navigation.cpp
    page.cpp
    pages.cpp
    places.cpp
    prompts.cpp
    window.cpp
    wire.cpp
)
target_include_directories(kiro_platform_web PRIVATE ${PROJECT_SOURCE_DIR}/src)
target_include_directories(kiro_platform_web SYSTEM PRIVATE ${JNI_INCLUDE_DIRS} ${KREATE_JNI_INCLUDE_DIRS})
target_link_libraries(kiro_platform_web PRIVATE
    "${KIRO_WEBVIEW2}/../${kiro_webview2_architecture}/WebView2LoaderStatic.lib"
    advapi32
    ole32
    shlwapi
    user32
    version
)
kiro_harden_windows(kiro_platform_web)
