-keep class kotlin.Metadata { *; }

-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault

-keep interface com.yonatan.rapsodogolf.data.remote.** { *; }

-keep class com.yonatan.rapsodogolf.data.remote.dto.** { *; }

-keep class com.yonatan.rapsodogolf.data.local.entity.** { *; }
-keep class com.yonatan.rapsodogolf.data.local.database.** { *; }
-keep class com.yonatan.rapsodogolf.data.local.dao.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }

-keep class com.yonatan.rapsodogolf.domain.model.** { *; }

-keep class com.yonatan.rapsodogolf.ui.**UiState { *; }
-keep class com.yonatan.rapsodogolf.ui.**UiModel { *; }

-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**

-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**

-dontwarn coil3.**
-dontwarn coil3.network.**

