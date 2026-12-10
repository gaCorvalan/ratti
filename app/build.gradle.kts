import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

fun env(name: String): String = providers.environmentVariable(name).orElse("").get()

fun primeraLinea(value: String): String = value.trim().lineSequence().first().trim()

fun googleWebClientId(): String {
    val desdeEntorno = primeraLinea(env("GOOGLE_WEB_CLIENT_ID"))
    if (desdeEntorno.isNotEmpty()) {
        return desdeEntorno
    }
    val archivo = rootProject.file("local.properties")
    if (!archivo.exists()) {
        return ""
    }
    return primeraLinea(
        Properties().apply { archivo.inputStream().use(::load) }
            .getProperty("GOOGLE_WEB_CLIENT_ID")
            .orEmpty(),
    )
}

fun versionCodeRelease(): Int {
    val raw = env("RATTI_VERSION_CODE").trim()
    if (raw.isEmpty()) {
        return 1
    }
    val code = raw.toIntOrNull()
    if (code == null || code <= 0) {
        error("RATTI_VERSION_CODE tiene que ser un entero mayor a 0. Llegó: $raw")
    }
    return code
}

fun versionNameRelease(): String {
    val raw = env("RATTI_VERSION_NAME").trim()
    if (raw.isEmpty()) {
        return "0.1.0"
    }
    return raw
}

val rutaKeystore = env("RATTI_KEYSTORE_FILE").trim()
val passwordKeystore = env("RATTI_KEYSTORE_PASSWORD")
val aliasClave = env("RATTI_KEY_ALIAS").trim()
val passwordClave = env("RATTI_KEY_PASSWORD")

val releaseFirmado: Boolean = run {
    val partes = listOf(rutaKeystore, passwordKeystore, aliasClave, passwordClave)
    val presentes = partes.count { it.isNotEmpty() }
    when {
        presentes == 0 -> false
        presentes < partes.size ->
            error(
                "Para firmar el release hacen falta RATTI_KEYSTORE_FILE, RATTI_KEYSTORE_PASSWORD, RATTI_KEY_ALIAS y RATTI_KEY_PASSWORD.",
            )
        !file(rutaKeystore).isFile ->
            error("RATTI_KEYSTORE_FILE no es un archivo: $rutaKeystore")
        else -> true
    }
}

fun buildConfigString(value: String): String {
    val escaped = value
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "")
        .replace("\r", "")
    return "\"$escaped\""
}

android {
    namespace = "com.gacorvalan.ratti"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.gacorvalan.ratti"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = versionCodeRelease()
        versionName = versionNameRelease()
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", buildConfigString(googleWebClientId()))
    }

    signingConfigs {
        if (releaseFirmado) {
            create("release") {
                storeFile = file(rutaKeystore)
                storePassword = passwordKeystore
                keyAlias = aliasClave
                keyPassword = passwordClave
            }
        }
    }

    buildTypes {
        release {
            if (releaseFirmado) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        baseline = file("lint-baseline.xml")
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.isReturnDefaultValues = true
    }
}

tasks.withType<Test>().configureEach {
    systemProperty("robolectric.pixelCopyRenderMode", "hardware")
    systemProperty(
        "ratti.capturas.dir",
        rootProject.layout.projectDirectory.dir("verify-output").asFile.absolutePath,
    )
    if (providers.gradleProperty("ratti.capturas").orNull == "true") {
        systemProperty("roborazzi.test.record", "true")
        outputs.dir(rootProject.layout.projectDirectory.dir("verify-output"))
    } else {
        filter {
            excludeTestsMatching("com.gacorvalan.ratti.verify.CapturasPantallasTest")
        }
    }
}

dependencies {
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.google.identity.googleid)
    implementation(libs.play.services.auth)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(libs.junit)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
}
