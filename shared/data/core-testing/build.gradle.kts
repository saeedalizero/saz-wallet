plugins {
    id("saz.feature")
    id("saz.room")
}

android {
    namespace = "com.saz.data.testing"
}

dependencies {
    implementation(projects.shared.data.core)
}
