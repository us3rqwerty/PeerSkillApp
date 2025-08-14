// app/build.gradle.kts (Module: app)

plugins { // THIS IS THE ONLY PLUGINS BLOCK THAT SHOULD BE PRESENT
    id("com.android.application")
    id("com.google.gms.google-services") // Ensure this is present
    id("org.jetbrains.kotlin.android") // Keep this if you have any Kotlin code or for build system
}

android {
    namespace = "com.example.peerskillapp"

    compileSdk = 35 // Your compile SDK version

    defaultConfig {
        applicationId = "com.example.peerskillapp"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    // Core AndroidX UI Libraries (Explicit versions)
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0") // For Material Design components (CardView, Button styling)
    implementation("androidx.cardview:cardview:1.0.0") // For CardView
    implementation("androidx.gridlayout:gridlayout:1.0.0") // For GridLayout
    implementation("androidx.constraintlayout:constraintlayout:2.1.4") // For ConstraintLayout

    // RecyclerView (for displaying lists of skills)
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // Firebase Platform BOM (to manage compatible Firebase library versions)
    implementation(platform("com.google.firebase:firebase-bom:32.8.0"))



    // Firebase Specific SDKs (Explicit versions, managed by BOM)
    implementation("com.google.firebase:firebase-auth") // Firebase Authentication
    implementation("com.google.firebase:firebase-database") // Firebase Realtime Database

    // Testing Dependencies
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")

    // Remove these if they are not explicitly defined in libs.versions.toml
    // and are not needed, or if you prefer explicit versions.
    // If you need credentials/googleid, you'll need to add their explicit versions here.
    // For now, removing to simplify and resolve conflicts.
    // implementation(libs.activity)
    // implementation(libs.credentials)
    // implementation(libs.credentials.play.services.auth)
    // implementation(libs.googleid)
}
