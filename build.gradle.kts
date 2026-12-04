// AGP 9.5.3 is the pinned stable plugin; Gradle 9.8.2 satisfies its Gradle 9.6.0 minimum.
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("com.google.gms.google-services") version "4.4.2" apply false
}
