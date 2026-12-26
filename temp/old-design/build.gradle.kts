plugins {
    id("saz.feature")
}

android {
    namespace = "com.saz.design"
}

dependencies {
    implementation(projects.shared.base)
    implementation(projects.shared.ui.core)

    implementation(projects.shared.domain)
}