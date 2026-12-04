// AGP 9.5.3 is pinned; the wrapper uses Gradle 9.6.1 (AGP 9.5.3 requires Gradle 9.6.0 or newer).
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("com.google.gms.google-services") version "4.4.2" apply false
}
