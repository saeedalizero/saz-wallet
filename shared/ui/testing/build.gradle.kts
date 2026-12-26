plugins {
    id("saz.feature")
}

android {
    namespace = "com.saz.ui.testing"
}

dependencies {
    implementation(libs.molecule.runtime)
    implementation(projects.shared.ui.core)

    // for this module we need test deps as "implementation" and not only "testImplementation"
    // because it'll be added as "testImplementation"
    implementation(libs.bundles.testing)
    implementation(libs.paparazzi)
}
