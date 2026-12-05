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

// Sign the macOS app with the local "hop-dev" certificate and install it into /Applications.
// A stable signature lets macOS keep permissions such as Full Disk Access across rebuilds.
val macAppPath: String = layout.buildDirectory.dir("compose/binaries/main/app/hop.app").get().asFile.absolutePath

val signMacApp by tasks.registering(Exec::class) {
  group = "distribution"
  description = "Signs the macOS app with the hop-dev certificate"
  dependsOn("createDistributable")
  commandLine("codesign", "--force", "--deep", "-s", "hop-dev", macAppPath)
}

tasks.register<Exec>("installMacApp") {
  group = "distribution"
  description = "Signs the macOS app and installs it into /Applications, replacing any previous copy"
  dependsOn(signMacApp)
  commandLine("sh", "-c", "pkill -x hop; rm -rf /Applications/hop.app && ditto \"$0\" /Applications/hop.app", macAppPath)
}
