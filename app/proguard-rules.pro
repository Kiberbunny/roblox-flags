# Базовые правила для R8.

# Атрибуты аннотаций
-keepattributes *Annotation*

# Shizuku: the app calls its public API directly and resolves newProcess by reflection.
-keep class rikka.shizuku.Shizuku {
    public static *** *(...);
}
-keep public class rikka.shizuku.ShizukuProvider {
    public <init>();
}
-dontwarn rikka.shizuku.**
