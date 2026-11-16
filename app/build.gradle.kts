import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.googleServices)
    alias(libs.plugins.hiltPlugin)
    jacoco
}

val useFirebaseEmulators =
    providers.gradleProperty("useFirebaseEmulators").orNull?.toBoolean() ?: false

val localFirebaseConfig = Properties().apply {
    val envFile = project.file(".env")
    if (envFile.exists()) envFile.inputStream().use { load(it) }
}
val firebaseProjectId = localFirebaseConfig.getProperty("FIREBASE_PROJECT_ID", "")
val firestoreDatabaseId = localFirebaseConfig.getProperty("FIRESTORE_DATABASE_ID", "")
val firebaseStorageBucket = localFirebaseConfig.getProperty("FIREBASE_STORAGE_BUCKET", "")

android {
    namespace = "com.example.campuschowk"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.campuschowk"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "com.example.campuschowk.CampusChowkTestRunner"

        buildConfigField("boolean", "USE_FIREBASE_EMULATORS", useFirebaseEmulators.toString())
        buildConfigField("String", "FIREBASE_PROJECT_ID", "\"" + firebaseProjectId + "\"")
        buildConfigField("String", "FIRESTORE_DATABASE_ID", "\"" + firestoreDatabaseId + "\"")
        buildConfigField("String", "FIREBASE_STORAGE_BUCKET", "\"" + firebaseStorageBucket + "\"")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(platform(libs.firebaseBom))
    implementation(libs.firebaseAuth)
    implementation(libs.firebaseFirestore)
    implementation(libs.firebaseStorage)
    implementation(libs.firebaseAppCheckPlayIntegrity)
    debugImplementation(libs.firebaseAppCheckDebug)
    implementation(libs.hiltRuntime)
    implementation(libs.lifecycleViewmodel)
    implementation(libs.lifecycleLivedata)
    implementation(libs.androidxCredentials)
    implementation(libs.credentialsPlayServicesAuth)
    implementation(libs.googleId)
    implementation(libs.activityKtx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espressoCore)
    androidTestImplementation(libs.testRunner)
    androidTestImplementation(libs.testRules)
    androidTestImplementation(libs.uiAutomator)
    androidTestImplementation(libs.hiltAndroidTesting)
    androidTestAnnotationProcessor(libs.hiltCompiler)
    testImplementation(libs.lifecycleViewmodel)
    testImplementation(libs.lifecycleLivedata)
    testImplementation(libs.archCoreTesting)
    annotationProcessor(libs.hiltCompiler)
    androidTestImplementation(libs.extJunit)
}
