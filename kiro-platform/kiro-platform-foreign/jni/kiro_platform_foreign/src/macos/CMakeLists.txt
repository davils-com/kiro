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

enable_language(C)
enable_language(OBJC)
include("${PROJECT_SOURCE_DIR}/cmake/HardeningMacos.cmake")

find_package(JNI REQUIRED)

add_library(kiro_platform_foreign SHARED
    call.m
    guard.m
    shape.c
)
target_include_directories(kiro_platform_foreign SYSTEM PRIVATE ${JNI_INCLUDE_DIRS} ${KREATE_JNI_INCLUDE_DIRS})
target_link_libraries(kiro_platform_foreign PRIVATE
    "-framework CoreFoundation"
    "-framework Foundation"
    ffi
    objc
)
kiro_harden_macos(kiro_platform_foreign)

add_subdirectory(probe)
