plugins { id("com.android.application") version "8.7.3" }
android { namespace = "com.kls.connect"; compileSdk = 35
defaultConfig { applicationId = "com.kls.connect"; minSdk = 23; targetSdk = 35; versionCode = 4; versionName = "0.3.1" }
}

dependencies { implementation("com.journeyapps:zxing-android-embedded:4.3.0") }
