plugins {
    id("saz.widget")
}

android {
    namespace = "com.saz.widget"
}

dependencies {
    implementation(projects.shared.base)
    implementation(projects.shared.domain)
}
