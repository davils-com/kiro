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

-keepclasseswithmembernames class com.davils.kiro.platform.foreign.** {
    native <methods>;
}
-keepclassmembers class com.davils.kiro.platform.foreign.ForeignCallback {
    java.lang.Object call(java.lang.Object[]);
}
-keepclassmembers class com.davils.kiro.platform.foreign.windows.MediaBytes {
    int read(long, java.nio.ByteBuffer);
}
-keepclassmembers class com.davils.kiro.platform.foreign.windows.ToastCalls {
    void activated(java.lang.String, java.lang.String);
    void dismissed(java.lang.String, int);
    void failed(java.lang.String, int);
}
-keepclassmembers class com.davils.kiro.platform.foreign.windows.TransportCalls {
    void placed(long);
    void pressed(int);
}
