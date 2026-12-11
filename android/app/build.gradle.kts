plugins {
    id("com.android.application")
}

android {
    namespace = "com.yunpet.pet"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.yunpet.pet"
        minSdk = 26
        targetSdk = 35
        versionCode = 359
        versionName = "1.1.1"
    }

    flavorDimensions += "env"
    productFlavors {
        create("prod") {
            dimension = "env"
            resValue("string", "app_name", "\u4e91\u5ba0\u7269")
            buildConfigField("String", "BASE", "\"http://114.215.185.147:8080\"")
        }
        create("dev") {
            dimension = "env"
            applicationIdSuffix = ".test"
            versionNameSuffix = "-test"
            resValue("string", "app_name", "\u4e91\u5ba0\u7269\u6d4b\u8bd5\u7248")
            buildConfigField("String", "BASE", "\"http://114.215.185.147:8081\"")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("me.leolin:ShortcutBadger:1.1.22@aar")
}
