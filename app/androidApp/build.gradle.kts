import java.util.Properties

plugins {
    id("com.android.application")
    kotlin("android")
    kotlin("plugin.compose")
}

// Der Signierschlüssel liegt außerhalb des Repos. `keystore.properties` (nicht eingecheckt) sagt, wo.
val signing = Properties().apply {
    rootProject.file("keystore.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

android {
    namespace = "de.opensprings.app.android"
    compileSdk = 36
    defaultConfig {
        applicationId = "de.opensprings.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 6
        versionName = "0.5.0"
    }
    signingConfigs {
        if (signing.containsKey("storeFile")) create("release") {
            storeFile = file(signing.getProperty("storeFile"))
            storePassword = signing.getProperty("storePassword")
            keyAlias = signing.getProperty("keyAlias")
            keyPassword = signing.getProperty("keyPassword")
        }
    }
    buildTypes {
        release {
            // Ohne keystore.properties entsteht eine unsignierte APK, die sich nicht installieren lässt.
            signingConfig = signingConfigs.findByName("release")
            // Kein Verkleinern: Es spart Platz, kann aber Trixnity und die Verschlüsselung still beschädigen.
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures { compose = true; buildConfig = true }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

kotlin { jvmToolchain(21) }

dependencies {
    implementation(project(":shared"))
    implementation("io.ktor:ktor-client-okhttp:3.5.2")
    // Ablage auf dem Gerät: Room-Datenbank von Trixnity, verschlüsselt über sqlitenity.
    implementation(platform("de.connect2x.trixnity:trixnity-bom:5.13.0"))
    implementation("de.connect2x.trixnity:trixnity-client")
    implementation("de.connect2x.trixnity:trixnity-client-repository-room")
    implementation("de.connect2x.sqlitenity:sqlitenity-encrypted-driver:0.0.8")
    implementation(platform("androidx.compose:compose-bom:2025.10.00"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")

    // QR-Codes lesen und zeichnen, ohne Google-Dienste (ZXing, Apache-2.0).
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")
    // Oberflächentests ohne Gerät: Robolectric rendert die Bildschirme, Roborazzi speichert sie als Bild.
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.50.0")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.50.0")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

tasks.withType<Test>().configureEach {
    systemProperty("roborazzi.test.record", "true") // Bilder landen in build/screens
    testLogging { events("passed", "failed", "skipped") }
}

// Lizenzhinweise: beim Bau aus den Beschreibungen (POM) aller Bibliotheken gelesen, die in der App landen.
// Das Ergebnis liegt als Datei in der App (assets/lizenzen.txt) und steht dort unter „Lizenzen“.
val licenseDir = layout.buildDirectory.dir("generated/lizenzen")
val licenseNotices = tasks.register("licenseNotices") {
    val out = licenseDir.map { it.file("lizenzen.txt") }
    outputs.file(out)
    doLast {
        val ids = configurations.getByName("releaseRuntimeClasspath").incoming.resolutionResult.allComponents
            .mapNotNull { it.id as? org.gradle.api.artifacts.component.ModuleComponentIdentifier }
        fun pom(group: String, name: String, version: String): org.w3c.dom.Document? {
            val file = dependencies.createArtifactResolutionQuery().forModule(group, name, version)
                .withArtifacts(org.gradle.maven.MavenModule::class.java, org.gradle.maven.MavenPomArtifact::class.java)
                .execute().resolvedComponents.flatMap { it.getArtifacts(org.gradle.maven.MavenPomArtifact::class.java) }
                .filterIsInstance<org.gradle.api.artifacts.result.ResolvedArtifactResult>().firstOrNull()?.file ?: return null
            return javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        }
        fun org.w3c.dom.Element.child(tag: String) =
            (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<org.w3c.dom.Element>().firstOrNull { it.tagName == tag }
        // Steht die Lizenz nicht in der eigenen Beschreibung, steht sie oft in der übergeordneten.
        fun licenses(group: String, name: String, version: String, depth: Int = 0): List<String> {
            val root = pom(group, name, version)?.documentElement ?: return emptyList()
            val own = root.child("licenses")?.let { list ->
                (0 until list.childNodes.length).map { list.childNodes.item(it) }.filterIsInstance<org.w3c.dom.Element>()
                    .map { listOfNotNull(it.child("name")?.textContent?.trim(), it.child("url")?.textContent?.trim()).joinToString(", ") }
            }.orEmpty()
            if (own.isNotEmpty() || depth > 3) return own
            val parent = root.child("parent") ?: return emptyList()
            return licenses(
                parent.child("groupId")!!.textContent.trim(), parent.child("artifactId")!!.textContent.trim(),
                parent.child("version")!!.textContent.trim(), depth + 1,
            )
        }
        // Dieselbe Lizenz steht in den Beschreibungen unter vielen Schreibweisen: auf eine Überschrift bringen.
        fun tidy(text: String) = when {
            "Apache" in text && "2.0" in text -> "Apache-2.0 (https://www.apache.org/licenses/LICENSE-2.0.txt)"
            text.startsWith("MIT") -> "MIT (https://opensource.org/license/mit)"
            else -> text
        }
        val modules = ids.distinctBy { "${it.group}:${it.module}" }.sortedBy { "${it.group}:${it.module}" }
        val stated = modules.associateWith { licenses(it.group, it.module, it.version).map(::tidy).distinct().joinToString(" und ") }
        // Teile für einzelne Plattformen (…-android, …-jvm) nennen oft keine Lizenz. Dann gilt die der Geschwister
        // aus derselben Gruppe, sofern die sich einig sind.
        val byGroup = stated.entries.filter { it.value.isNotEmpty() }.groupBy({ it.key.group }, { it.value }).mapValues { it.value.distinct() }
        // Für diese Gruppen nennt die Beschreibung keine Lizenz. Nachgesehen bei den Projekten selbst.
        val byHand = mapOf("com.google.guava" to tidy("Apache 2.0"), "io.insert-koin" to tidy("Apache 2.0"))
        val byLicense = modules.groupBy { module ->
            stated.getValue(module).ifEmpty {
                byGroup[module.group]?.singleOrNull()?.let { "$it, übernommen von den übrigen Teilen derselben Gruppe" }
                    ?: byHand[module.group]?.let { "$it, von Hand nachgetragen (steht nicht in der Beschreibung)" }
                    ?: "Lizenz in der Beschreibung nicht angegeben"
            }
        }
        out.get().asFile.apply { parentFile.mkdirs() }.writeText(buildString {
            appendLine("OpenSprings ist freie Software unter der GNU Affero General Public License, Version 3 (AGPL-3.0).")
            appendLine("Der Quellcode: https://github.com/muka-dev/opensprings")
            appendLine()
            appendLine("Die App verwendet die folgenden Bibliotheken. Die Liste entsteht beim Bau aus den Angaben der Bibliotheken selbst.")
            appendLine("Die Verschlüsselung kommt von vodozemac (Apache-2.0), eingebunden über Trixnity. Die verschlüsselte Datenbank kommt von sqlitenity (Apache-2.0) und baut auf SQLite auf.")
            byLicense.toSortedMap().forEach { (license, list) ->
                appendLine().appendLine(license)
                list.forEach { appendLine("  ${it.group}:${it.module} ${it.version}") }
            }
        })
    }
}
android.sourceSets["main"].assets.srcDir(licenseDir)
tasks.named("preBuild") { dependsOn(licenseNotices) }
