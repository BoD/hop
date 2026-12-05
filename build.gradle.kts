plugins {
  alias(libs.plugins.compose.hotReload).apply(false)
  alias(libs.plugins.compose.multiplatform).apply(false)
  alias(libs.plugins.compose.compiler).apply(false)
  alias(libs.plugins.kotlin.multiplatform).apply(false)
  alias(libs.plugins.kotlin.serialization).apply(false)
  alias(libs.plugins.sqldelight).apply(false)
  alias(libs.plugins.tapmoc).apply(false)
}

// Compose will use the group name as the package name where to generate the Res class.
allprojects {
  group = "org.jraf.hop"
  version = "1.0.0"
}


// To install a self-signed certificate for macOS development:
// - Open Keychain Access, then choose Keychain Access › Certificate Assistant › Create a Certificate.
// - Name it `hop-dev`. Set 'Identity Type' to 'Self Signed Root' and 'Certificate Type' to 'Code Signing'. Click 'Create'.

// `./gradlew refreshVersions` to update dependencies
// `./gradlew :desktopApp:run` to run the application
// `./gradlew createDistributable` to build the application (results in `desktopApp/build/compose/binaries/main/app/hop.app`)
// `./gradlew packageDistributionForCurrentOS` to package the application installer (results in `desktopApp/build/compose/binaries/main/dmg/hop-1.0.0.dmg`)
// `./gradlew installMacApp` to build and copy the application to `/Applications`. Requires a self signed certificate named `hop-dev` to be installed in the macOS keychain (see above).
