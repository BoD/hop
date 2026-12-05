
import org.jetbrains.compose.desktop.application.dsl.AotMode
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.compose.multiplatform)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.compose.hotReload)
  alias(libs.plugins.tapmoc)
}

kotlin {
  jvm("desktop") {
  }

  sourceSets {
    val desktopMain = getByName("desktopMain")

    desktopMain.apply {
      dependencies {
        implementation(libs.compose.ui)
        implementation(libs.compose.components.resources)
        implementation(libs.kotlinx.coroutines.swing)
        implementation(libs.jkeymaster)
        implementation(libs.jna)
        implementation(libs.logback)

        implementation(project(":macOSBridge"))
        implementation(project(":action-app"))
        implementation(project(":action-bookmark"))
        implementation(project(":action-browserHistory"))
        implementation(project(":action-url"))
        implementation(project(":action-webSearch"))
        implementation(project(":action-calculator"))
        implementation(project(":action-wikipedia"))
        implementation(project(":ui"))
      }
    }
  }
}

// Name of the local self-signed certificate is "Developer ID Application: hop-dev"
val macSigningIdentity = "hop-dev"

compose.desktop {
  application {
    mainClass = "org.jraf.hop.desktopapp.MainKt"

    buildTypes.release.aot {
      mode = AotMode.AotPrebuild
      logging = true
    }

    nativeDistributions {
      targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
      packageName = "hop"
      packageVersion = rootProject.version.toString()
      vendor = "Benoit 'BoD' Lubek"
      copyright = "Copyright (C) 2026-present Benoit 'BoD' Lubek (BoD@JRAF.org)"
      licenseFile.set(rootProject.file("COPYING"))

      // Include `java.sql` in the bundled Java runtime, needed for SQLDelight
      modules("java.sql")

      macOS {
        iconFile.set(rootProject.file("etc/logo/hop.icns"))
        bundleID = "org.jraf.hop.desktopapp"

        // Sign with a local self-signed certificate named "Developer ID Application: hop-dev" (Compose adds the
        // "Developer ID Application: " prefix to the identity). A stable signature lets macOS keep permissions
        // such as Full Disk Access across rebuilds. Compose's default entitlements allow the JVM to run under the
        // hardened runtime (JIT, unsigned executable memory, no library validation).
        signing {
          sign.set(true)
          identity.set(macSigningIdentity)
        }

        infoPlist {
          extraKeysRawXml = """
            <key>LSUIElement</key>
            <string>true</string>
          """.trimIndent()
        }
      }
    }
  }
}

compose.resources {
  generateResClass = always
}

tapmoc {
  java(17)
  kotlin("2.3.20")
  checkDependencies()
}

// Install the signed macOS app into /Applications, replacing any previous copy
val macAppPath: String = layout.buildDirectory.dir("compose/binaries/main/app/hop.app").get().asFile.absolutePath

tasks.register<Exec>("installMacApp") {
  group = "distribution"
  description = "Installs the signed macOS app into /Applications, replacing any previous copy"
  dependsOn("createDistributable")
  commandLine("sh", "-c", "pkill -x hop; rm -rf /Applications/hop.app && ditto \"$0\" /Applications/hop.app", macAppPath)
}

// jpackage signs the app inside the .dmg but not the .dmg itself
val signMacDmg = tasks.register<Exec>("signMacDmg") {
  group = "distribution"
  description = "Signs the macOS .dmg"
  val dmgDir = layout.buildDirectory.dir("compose/binaries/main/dmg").get().asFile.absolutePath
  commandLine("sh", "-c", "codesign --force --timestamp -s \"Developer ID Application: $1\" \"$0\"/*.dmg", dmgDir, macSigningIdentity)
}

// packageDmg is registered late by the Compose plugin, so match it lazily
tasks.matching { it.name == "packageDmg" }.configureEach {
  finalizedBy(signMacDmg)
}
