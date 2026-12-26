plugins {
    id("saz.feature")
}

android {
    namespace = "com.saz.ui"
}

dependencies {
    implementation(projects.shared.base)
    implementation(projects.shared.domain)
}