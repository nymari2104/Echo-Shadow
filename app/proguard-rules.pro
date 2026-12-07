# Keep readable file names and line numbers in Play Console crash reports
-keepattributes SourceFile,LineNumberTable

# Keep core data models and enums used for level serialization and state snapshots
-keep class com.example.core.LevelData { *; }
-keep class com.example.core.GridCoord { *; }
-keep class com.example.core.OneWayTile { *; }
-keep class com.example.core.LadderSegment { *; }
-keep class com.example.core.TeleportPair { *; }
-keep class com.example.core.Direction { *; }
-keep class com.example.core.DefeatReason { *; }
-keep class com.example.data.SavedEchoProgress { *; }

# Keep Google Mobile Ads & UMP Consent callbacks safe under R8
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.gms.ads.**
-dontwarn com.google.android.ump.**
