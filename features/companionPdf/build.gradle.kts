plugins {
  id("de.clio.library")
  id("de.clio.compose")
  alias(libs.plugins.metro)
}

dependencies {
  implementation(projects.core.common)
  implementation(projects.core.data.api)
  implementation(projects.core.documentfile)
  implementation(projects.core.strings)
  implementation(projects.core.ui)
  implementation(projects.navigation)
  implementation(libs.pdfbox.android)
  implementation(libs.navigation3.ui)
}
