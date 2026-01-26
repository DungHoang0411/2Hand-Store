plugins {
    alias(libs.plugins.android.application) apply false
    id("com.android.library") version "8.2.0" apply false // Thay bằng dòng này
    alias(libs.plugins.kotlin.android) apply false
    id("com.google.gms.google-services") version "4.4.2" apply false
}