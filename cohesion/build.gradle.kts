plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.maven.publish)
}

android {
    namespace = "io.github.zainbits.cohesion"
    compileSdk = 36

    defaultConfig {
        // Android 13+: RuntimeShader (AGSL) is the newest platform API the engine uses.
        minSdk = 33
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

kotlin {
    explicitApi()
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui.graphics)

    testImplementation(libs.junit)
}

mavenPublishing {
    publishToMavenCentral(automaticRelease = false)
    // Maven Central needs signed artifacts; local test publishes (publishToMavenLocal) do not.
    if (providers.gradleProperty("signingInMemoryKey").isPresent) signAllPublications()
    coordinates(
        groupId = providers.gradleProperty("GROUP").get(),
        artifactId = "cohesion",
        version = providers.gradleProperty("VERSION_NAME").get(),
    )

    pom {
        name.set("Cohesion")
        description.set("The shared engine under the Vitreous glass and Meniscus nav bar libraries for Jetpack Compose: backdrop recording, an AGSL liquid glass pass for any outline, and elastic pull springs.")
        inceptionYear.set("2026")
        url.set("https://github.com/zainbits/cohesion")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("zainbits")
                name.set("Zain Shaikh")
                url.set("https://github.com/zainbits")
            }
        }
        scm {
            url.set("https://github.com/zainbits/cohesion")
            connection.set("scm:git:git://github.com/zainbits/cohesion.git")
            developerConnection.set("scm:git:ssh://git@github.com/zainbits/cohesion.git")
        }
    }
}
