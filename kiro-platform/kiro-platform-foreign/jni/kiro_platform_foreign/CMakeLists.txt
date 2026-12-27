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

cmake_minimum_required(VERSION 3.20)

if(CMAKE_HOST_SYSTEM_NAME STREQUAL "Darwin")
    set(CMAKE_OSX_DEPLOYMENT_TARGET 11.0 CACHE STRING "The oldest macOS the native library runs on.")
    set(CMAKE_OSX_SYSROOT macosx CACHE STRING "The SDK of the Xcode that is selected.")
    set(CMAKE_C_COMPILER /usr/bin/clang CACHE FILEPATH "The compiler of Xcode.")
    set(CMAKE_OBJC_COMPILER /usr/bin/clang CACHE FILEPATH "The compiler of Xcode.")
endif()

project(kiro_platform_foreign LANGUAGES NONE)

if(CMAKE_HOST_SYSTEM_NAME STREQUAL "Linux")
    add_subdirectory(src/linux)
endif()

if(APPLE)
    add_subdirectory(src/macos)
endif()

if(WIN32)
    add_subdirectory(src/windows)
endif()
