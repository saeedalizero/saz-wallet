plugins {
    id("saz.feature")
}

android {
    namespace = "com.saz.data.model.testing"
}

dependencies {
    implementation(projects.shared.data.model)

    implementation(libs.bundles.testing)
}