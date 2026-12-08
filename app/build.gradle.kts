plugins { id("com.android.application") version "8.7.3" }
android { namespace = "com.kls.connect"; compileSdk = 35
defaultConfig { applicationId = "com.kls.connect"; minSdk = 23; targetSdk = 35; versionCode = 6; versionName = "0.3.3" }
}

dependencies { implementation("com.journeyapps:zxing-android-embedded:4.3.0") }

dependencies { implementation("androidx.core:core:1.13.1") }
