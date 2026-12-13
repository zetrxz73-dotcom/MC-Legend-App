# ==========================================
# MineHub - R8 / ProGuard Security Rules
# ==========================================

# Preserve JNI class and native method names.
-keep class com.legend.mc.BridgerEngine {
    native <methods>;
}

# Preserve metadata required by annotations and reflection.
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Preserve source and line information for useful crash diagnostics.
-keepattributes SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile
