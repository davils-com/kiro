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

add_library(kiro_platform_foreign SHARED
    base/com.cpp
    base/java.cpp
    base/runtime.cpp
    dialog/folder.cpp
    dialog/folders.cpp
    media/bytes.cpp
    media/reader.cpp
    media/readers.cpp
    media/sample.cpp
    sound/endpoints.cpp
    sound/speaker.cpp
    sound/speakers.cpp
    sound/transport.cpp
    sound/transports.cpp
    toast/recent.cpp
    toast/shown.cpp
    toast/toaster.cpp
    toast/toasters.cpp
    web/browser.cpp
    web/chromium.cpp
    web/content.cpp
    web/folder.cpp
    web/line.cpp
    web/mailbox.cpp
    web/navigation.cpp
    web/page.cpp
    web/places.cpp
    web/prompts.cpp
    web/window.cpp
    web/wire.cpp
)
set_source_files_properties(sound/endpoints.cpp PROPERTIES COMPILE_DEFINITIONS INITGUID)
target_include_directories(kiro_platform_foreign PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})
target_include_directories(kiro_platform_foreign SYSTEM PRIVATE ${JNI_INCLUDE_DIRS} ${KREATE_JNI_INCLUDE_DIRS})
target_link_libraries(kiro_platform_foreign PRIVATE
    "${KIRO_WEBVIEW2}/../${kiro_webview2_architecture}/WebView2LoaderStatic.lib"
    advapi32
    delayimp
    mfplat
    mfreadwrite
    mfuuid
    ole32
    propsys
    runtimeobject
    shcore
    shell32
    shlwapi
    user32
    version
)
target_link_options(kiro_platform_foreign PRIVATE /DELAYLOAD:mfplat.dll /DELAYLOAD:mfreadwrite.dll)
kiro_harden_windows(kiro_platform_foreign)
