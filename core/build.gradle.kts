plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-library`
}

dependencies {
    compileOnly(libs.paper.api)

    api(libs.koin.core)
    api(libs.kaml)
}
