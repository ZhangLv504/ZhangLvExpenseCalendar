# Room 生成的实现类通过反射实例化，保留注解与构造器
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**
