plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.serialization)
    id("com.vanniktech.maven.publish") version "0.36.0"
}

kotlin {
    jvmToolchain(21)

    jvm()
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        jvmMain.dependencies { }
        iosMain.dependencies { }
    }
}

val isLocalPublish = gradle.startParameter.taskNames.any {
    it.contains("publishToMavenLocal", ignoreCase = true)
}

mavenPublishing {
    publishToMavenCentral()
    if (!isLocalPublish) {
        signAllPublications()
    }

    coordinates(
        groupId = "dev.voir",
        artifactId = "optional",
        version = project.version.toString()
    )

    pom {
        name.set("Optional - Kotlin Multiplatform tri-state optional type")
        description.set("A Kotlin Multiplatform tri-state optional type for partial updates and patch DTOs, distinguishing absent, explicit null, and non-null values.")
        url.set("https://github.com/VoirDev/optional-kmp/")

        licenses {
            license {
                name.set("GNU Lesser General Public License, Version 3")
                url.set("https://www.gnu.org/licenses/lgpl-3.0.txt")
            }
        }

        developers {
            developer {
                id.set("checksanity")
                name.set("Gary Bezruchko")
                email.set("hello@voir.dev")
                organization.set("VOIR")
                organizationUrl.set("https://voir.dev")
            }
        }

        scm {
            url.set("https://github.com/VoirDev/optional-kmp/")
            connection.set("scm:git:git://github.com/VoirDev/optional-kmp.git")
            developerConnection.set("scm:git:ssh://git@github.com/VoirDev/optional-kmp.git")
        }
    }
}
