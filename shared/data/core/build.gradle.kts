plugins {
    id("saz.feature")
    id("saz.room")
    id("saz.integration.testing")
}

android {
    namespace = "com.saz.data"
}

dependencies {
    implementation(projects.shared.base)
    api(projects.shared.data.model)

    api(libs.datastore)
    implementation(libs.bundles.ktor)

    testImplementation(projects.shared.data.modelTesting)
    androidTestImplementation(libs.bundles.integration.testing)
    // hilt-work alone pulls in WorkManager 2.3.4, which crashes test processes on Android 12+.
    androidTestImplementation(libs.androidx.work)
}
