# Базовые правила для R8.

# Атрибуты аннотаций
-keepattributes *Annotation*

# Shizuku (официальный API) — на всякий случай, чтобы не сломать рефлексию/бinder
-keep class rikka.shizuku.** { *; }
-keep class moe.shizuku.** { *; }
-dontwarn rikka.shizuku.**
-dontwarn moe.shizuku.**

# Не выкидывать имена компонентов (Activity/Service) — их ссылает манифест
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
