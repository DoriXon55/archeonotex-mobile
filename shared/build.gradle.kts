import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.sqlDelight)
    alias(libs.plugins.kotlin.serialization)
}

abstract class GenerateAppConfig : DefaultTask() {
    @get:Input
    abstract val apiUrl: Property<String>

    @get:Input
    abstract val googleWebClientId: Property<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val file = outputDir.file("com/app/archeonotex/config/AppConfig.kt").get().asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |package com.app.archeonotex.config
            |
            |internal object AppConfig {
            |    const val API_URL: String = "${apiUrl.get()}"
            |    const val GOOGLE_WEB_CLIENT_ID: String = "${googleWebClientId.get()}"
            |}
            |""".trimMargin()
        )
    }
}

val localProperties = providers
    .fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    .asText
    .map { text ->
        text.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && "=" in it }
            .associate { it.substringBefore("=").trim() to it.substringAfter("=").trim() }
    }

fun appConfigValue(key: String, env: String, default: String): Provider<String> =
    localProperties.map { it[key].orEmpty() }
        .filter { it.isNotEmpty() }
        .orElse(providers.environmentVariable(env))
        .orElse(default)

val generateAppConfig = tasks.register<GenerateAppConfig>("generateAppConfig") {
    apiUrl = appConfigValue("archeonotex.apiUrl", "ARCHEONOTEX_API_URL", "http://localhost:8080")
    googleWebClientId = appConfigValue("archeonotex.googleWebClientId", "ARCHEONOTEX_GOOGLE_WEB_CLIENT_ID", "")
    outputDir = layout.buildDirectory.dir("generated/appConfig/commonMain/kotlin")
}















kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    compilerOptions{
        freeCompilerArgs.add("-opt-in=kotlin.uuid.ExperimentalUuidApi")
    }

    android {
        namespace = "com.app.archeonotex.shared"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt())
            {
                minorApiLevel = 1
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    sourceSets {

        getByName("androidHostTest").dependencies {
            implementation(libs.sqldelight.sqlite.driver)
            implementation(libs.multiplatform.settings.test)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.androidx.test.runner)
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.multiplatform.settings.test)
        }

        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.sqldelight.android)
            implementation(libs.koin.android)
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.credentials)
            implementation(libs.credentials.play.services.auth)
            implementation(libs.googleid)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.play.services.auth)

        }
        commonMain.dependencies {
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.sqldelight.coroutines)
            implementation(libs.kotlinx.datetime)
            implementation(libs.navigation.compose)
            implementation(libs.multiplatform.settings)
            implementation(libs.multiplatform.settings.no.arg)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.material.icons.extended)
            implementation(libs.ktor.client.core)
            implementation(libs.androidx.exifinterface)
        }

        commonMain {
            generatedKotlin.srcDir(generateAppConfig)
        }


        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }

        iosMain.dependencies {
            implementation(libs.sqldelight.native.driver)
            implementation(libs.ktor.client.darwin)
        }
    }


    sqldelight{
        databases{
            create("ArcheoNoteX"){
                packageName = "com.app.archeonotex.db"
            }
        }
    }

}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}