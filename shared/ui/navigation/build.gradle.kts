plugins {
    id("saz.feature")
}

android {
    namespace = "com.saz.navigation"
}

dependencies {
    implementation(projects.shared.base)
    implementation(projects.shared.domain)
    implementation(projects.shared.ui.core)
}
