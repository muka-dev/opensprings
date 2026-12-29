plugins {
    kotlin("multiplatform")
}

val trixnity = "5.13.0"
val ktor = "3.5.2"

kotlin {
    jvmToolchain(21)
    jvm()
    sourceSets {
        commonMain.dependencies {
            implementation(project.dependencies.platform("de.connect2x.trixnity:trixnity-bom:$trixnity"))
            implementation("de.connect2x.trixnity:trixnity-client")
            // Verschlüsselung kommt fertig aus vodozemac, nichts davon ist selbst gebaut.
            implementation("de.connect2x.trixnity:trixnity-client-cryptodriver-vodozemac")
        }
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation("io.ktor:ktor-client-java:$ktor")
            // Ablage auf der Platte wie später auf dem Gerät: Room-Datenbank, verschlüsselt.
            implementation("de.connect2x.trixnity:trixnity-client-repository-room")
            implementation("de.connect2x.sqlitenity:sqlitenity-encrypted-driver:0.0.8")
        }
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    // Die Tests brauchen einen lokalen Testbrunnen, siehe README.
    listOf("OPENSPRINGS_TEST_URL", "OPENSPRINGS_TEST_PW_ANNA", "OPENSPRINGS_TEST_PW_BEN").forEach {
        environment(it, System.getenv(it) ?: "")
    }
    testLogging { events("passed", "failed", "skipped") }
}
