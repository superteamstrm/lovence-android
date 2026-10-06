# Lovence — keep rules only with a measured reason (see android-minify). SDKs ship their own consumer rules
# (Adapty, AppsFlyer, Firebase, Billing, kotlinx-serialization, Room) — do not restate them.

# Crashlytics: line numbers must survive into the DEX or the de-obfuscated trace has none.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Skarb: skarb-2.2.10.aar ships a proguard.txt of 0 bytes (checked 2026-10-05). Purchase attribution
# breaks silently, not loudly, so keep the package whole.
-keep class com.bitlica.skarbsdk.** { *; }

# protobuf-lite (Skarb's gRPC stubs): protobuf-javalite ships no rules and MessageSchema resolves fields
# by getDeclaredField(name), so a renamed field breaks every protobuf message in the graph.
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite { <fields>; }
-dontwarn com.google.protobuf.**

# Room databases (ours and WorkManager's WorkDatabase_Impl): room-runtime's own keep has no member body,
# so R8 full mode may drop the no-arg constructor Room instantiates by reflection. Insurance; measured
# necessary on room-runtime 2.6.1, kept until a Room bump is re-checked.
-keepclassmembers class * extends androidx.room.RoomDatabase { public <init>(); }
