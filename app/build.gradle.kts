import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Car screen mockups for the README (tools/mockups.sh): Paparazzi draws them on the JVM. Only with
// -Pmockups, so ordinary builds and CI don't carry it; it doesn't support the configuration cache here.
val mockups = providers.gradleProperty("mockups").isPresent
if (mockups) apply(plugin = libs.plugins.paparazzi.get().pluginId)

// --- shiroikuma fork: per-build version tail --------------------------------------------------
// versionName = "<upstream>+<base date>.<HH-MM>.g<base sha>+NNN", versionCode = <upstream code> * 10000 + N,
// where N = BUILD_NUMBER from gradle.properties, bumped by every buildFork. Upstream's own versionCode /
// versionName literals in defaultConfig stay byte-identical and are read back there — never edit them.
//
// N runs MONOTONICALLY. It is reset to 1 only when upstream's versionCode itself moves — never merely
// because a sync moved the .g<sha> pin: an installer compares versionCode and nothing else. buildFork
// enforces this against LAST_BUILT_VERSION_CODE. See the global git-versioning skill.
val forkBuildNumber = (project.findProperty("BUILD_NUMBER") as String?)?.trim()?.toIntOrNull() ?: 1
val lastBuiltVersionCode = (project.findProperty("LAST_BUILT_VERSION_CODE") as String?)?.trim()?.toIntOrNull() ?: 0

// `providers.exec`, NOT a raw ProcessBuilder: the configuration cache is on, and it refuses a process
// started at configuration time. isIgnoreExitValue: a tree with no local `master` (shallow clone,
// tarball) must degrade to an empty pin, never fail the build.
val repoRootDir = project.rootDir
fun gitOutput(vararg command: String): String = try {
    providers.exec {
        commandLine(*command)
        workingDir = repoRootDir
        isIgnoreExitValue = true
    }.standardOutput.asText.get().trim()
} catch (e: Exception) {
    println("Git command [${command.joinToString(" ")}] failed [$e]")
    ""
}

// The upstream commit our patches sit on: the merge-base of HEAD and master (the upstream mirror) —
// NOT our own HEAD, and NOT master's tip (which overstates it while custom is not yet rebased).
val upstreamBaseSha = gitOutput("git", "merge-base", "HEAD", "master").take(8)

// That commit's committer time, in UTC (the raw epoch formatted here — never --date=format:), so
// versions sort chronologically and every build on one upstream base shares a pin.
val upstreamBaseStamp = if (upstreamBaseSha.length == 8) {
    gitOutput("git", "show", "-s", "--format=%ct", upstreamBaseSha).toLongOrNull()?.let {
        Instant.ofEpochSecond(it).atZone(ZoneOffset.UTC)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd.HH-mm"))
    } ?: ""
} else {
    ""
}

// `+` opens each top-level group; the pin's date, time and sha are dot-joined inside it.
val upstreamPin = when {
    upstreamBaseSha.length != 8 -> ""
    upstreamBaseStamp.length == 16 -> "+$upstreamBaseStamp.g$upstreamBaseSha"
    else -> "+g$upstreamBaseSha"          // git present but the timestamp lookup failed
}

// Zero-padded in the NAME only, so +002 sorts before +010. versionCode keeps the plain integer.
val paddedBuild = forkBuildNumber.toString().padStart(3, '0')

// --- shiroikuma fork: release signing from a gitignored keystore.properties ---------------------
// storeFile / keyAlias / storePasswordFile / keyPasswordFile. The passwords are read from files
// outside the tree (mode 600), so no password is ever written in a tracked file or a command line.
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) keystorePropertiesFile.inputStream().use { load(it) }
}
val useKeystoreProperties = keystorePropertiesFile.exists()
fun keystoreSecret(name: String): String? =
    keystoreProperties.getProperty(name)
        ?: keystoreProperties.getProperty("${name}File")?.let { file(it).readText().trim() }

android {
    namespace = "net.prototux.aare"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "shiroikuma.kuruma" // shiroikuma fork; the namespace stays upstream's
        // Android 7. Newer features need newer Android: notification channels and foreground-
        // service start (8), car audio by screen capture and the modern Wi-Fi join (10), Shizuku
        // capture (12); older phones fall back or go without. A one-time notice on Android 7
        // (MainActivity) lists what's limited there.
        minSdk = 24
        targetSdk = 37
        // The released version, raised in the release commit (the release workflow checks that the
        // tag matches): F-Droid builds the tag and reads it from here. versionCode is
        // major * 10000 + minor * 100 + patch. -PversionName / -PversionCode still override it.
        versionCode = 10600
        versionName = "1.6.0"
        providers.gradleProperty("versionCode").orNull?.let { versionCode = it.toInt() }
        providers.gradleProperty("versionName").orNull?.let { versionName = it }
        // shiroikuma fork: the tail goes on top of whatever upstream set above (see the fork block).
        versionCode = (versionCode ?: 0) * 10000 + forkBuildNumber
        versionName = "$versionName$upstreamPin+$paddedBuild"
        // The check for a newer release on GitHub (UpdateChecker): off with -Paare.updateCheck=false,
        // for stores that update the app themselves (F-Droid).
        buildConfigField("boolean", "UPDATE_CHECK", (providers.gradleProperty("aare.updateCheck").orNull != "false").toString())
    }

    signingConfigs {
        // Release key from the environment (the release workflow's secrets). Without it the
        // release APK is unsigned: use the debug one locally.
        val keystore = providers.environmentVariable("AARE_KEYSTORE").orNull
        if (keystore != null) {
            create("release") {
                storeFile = file(keystore)
                storePassword = providers.environmentVariable("AARE_KEYSTORE_PASSWORD").orNull
                keyAlias = providers.environmentVariable("AARE_KEY_ALIAS").orNull
                keyPassword = providers.environmentVariable("AARE_KEY_PASSWORD").orNull
            }
        }
        // shiroikuma fork: our own key, from keystore.properties (upstream's environment variables
        // above still win when they are set).
        if (useKeystoreProperties && findByName("release") == null) {
            create("release") {
                storeFile = file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreSecret("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreSecret("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
        aidl = true
    }
    if (mockups) sourceSets["test"].kotlin.srcDir("src/mockups/java")
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
    packaging {
        resources.excludes += setOf("META-INF/*.kotlin_module", "META-INF/versions/**")
    }
    lint {
        // a sideloaded app: no Play Store policy checks
        disable += setOf("ProtectedPermissions", "QueryAllPackagesPermission")
        disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
        // CI's check on every pull request (-Paare.apiCheck): only calls the oldest supported
        // Android doesn't have, which crash there and nowhere else. Everything else lint finds,
        // missing translations included, waits for the release's own lint.
        if (providers.gradleProperty("aare.apiCheck").isPresent) checkOnly += "NewApi"
    }
}

dependencies {
    implementation(project(":aap"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.service)
    implementation(libs.androidx.car.app)
    implementation(libs.androidx.car.app.projected)
    implementation(libs.media3.session)
    // The car screen's own video player (local videos, Jellyfin).
    implementation(libs.media3.exoplayer)
    // Jellyfin re-encodes heavy files for the car as HLS.
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.kotlinx.coroutines.android)
    // Car audio without the screen-capture consent: through Shizuku (adb rights), or Android's
    // audio-policy interface when installed as a privileged app (tools/magisk).
    implementation(libs.shizuku.api)
    implementation(libs.shizuku.provider)
    implementation(libs.hiddenapibypass)
    testImplementation(libs.junit)
    // vehicles.json and Jellyfin answers are parsed with the platform's org.json, which unit tests only see as a stub.
    testImplementation(libs.org.json)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// --- shiroikuma fork: archive naming + one-shot build task ---------------------------------------
val forkVersionName = android.defaultConfig.versionName ?: "0"
val forkVersionCode = android.defaultConfig.versionCode ?: 0
val forkUpstreamVersionCode = forkVersionCode / 10000

base {
    archivesName = "shiroikuma-kuruma_$forkVersionName"
}

tasks.register("buildFork") {
    group = "build"
    description = "Build the signed release APK, copy it to ~/tmp, and bump BUILD_NUMBER for next time."
    dependsOn("assembleRelease")
    // Configuration-cache-safe: every project-derived value is captured HERE; the doLast lambda must
    // not touch `layout` / `rootProject` / other project services.
    val apkName = "shiroikuma-kuruma_$forkVersionName.apk"
    val outputDirProvider = layout.buildDirectory.dir("outputs/apk/release")
    val propsFile = rootProject.file("gradle.properties")
    val versionCode = forkVersionCode
    val upstreamCode = forkUpstreamVersionCode
    val nextBuildNumber = forkBuildNumber + 1
    val signed = useKeystoreProperties
    // An unsigned build is never a release: without keystore.properties assembleRelease would
    // quietly produce an unsigned APK, and that must not land in ~/tmp under a release name.
    check(signed) {
        "keystore.properties is missing at the repository root — buildFork only produces the signed release. " +
            "See .claude/skills/build-apk/SKILL.md."
    }
    // A build whose versionCode does not exceed the highest one already produced cannot install over
    // it, so refuse to produce it rather than discover that on the phone.
    check(versionCode > lastBuiltVersionCode) {
        "versionCode $versionCode would not exceed the last built $lastBuiltVersionCode — an installer " +
            "reads this as a downgrade. Raise BUILD_NUMBER in gradle.properties (it keeps running upward " +
            "while upstream's versionCode stays at $upstreamCode); reset it to 1 only when that moves."
    }
    doLast {
        val outputDir = outputDirProvider.get().asFile
        val targetDir = File(System.getProperty("user.home"), "tmp").apply { mkdirs() }
        val apk = outputDir.listFiles { _, name -> name.endsWith(".apk") && !name.contains("unsigned") }?.firstOrNull()
            ?: throw GradleException("No signed APK found in $outputDir")
        val target = File(targetDir, apkName)
        // Never overwrite a build: every build is a record (CLAUDE.md, "Never delete an old build").
        check(!target.exists()) { "$target already exists — a build number was reused. Raise BUILD_NUMBER." }
        apk.copyTo(target)
        println("\u001b[1;36m>>> ${target.absolutePath}\u001b[0m")
        println("\u001b[1;36m>>> versionCode $versionCode\u001b[0m")

        // Auto-increment BUILD_NUMBER, and record the code just built as the new floor.
        val text = propsFile.readText()
        val bumped =
            if (Regex("(?m)^BUILD_NUMBER=").containsMatchIn(text))
                text.replace(Regex("(?m)^BUILD_NUMBER=.*$"), "BUILD_NUMBER=$nextBuildNumber")
            else text.trimEnd() + "\n\n# shiroikuma fork: per-build version tail\nBUILD_NUMBER=$nextBuildNumber\n"
        propsFile.writeText(
            if (Regex("(?m)^LAST_BUILT_VERSION_CODE=").containsMatchIn(bumped))
                bumped.replace(Regex("(?m)^LAST_BUILT_VERSION_CODE=.*$"), "LAST_BUILT_VERSION_CODE=$versionCode")
            else bumped.trimEnd() + "\nLAST_BUILT_VERSION_CODE=$versionCode\n"
        )
        println("\u001b[1;36m>>> BUILD_NUMBER bumped to $nextBuildNumber\u001b[0m")
    }
}
