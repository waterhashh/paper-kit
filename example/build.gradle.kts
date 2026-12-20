plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.shadow)
    alias(libs.plugins.run.paper)
}

dependencies {
    compileOnly(libs.paper.api)
    implementation(project(":core"))
}

tasks {
    jar {
        archiveClassifier.set("plain")
    }

    shadowJar {
        archiveClassifier.set("")
        // kotlin, koin and kaml are downloaded by the server from plugin.yml libraries
        dependencies {
            include(project(":core"))
        }
    }

    build {
        dependsOn(shadowJar)
    }

    processResources {
        val props = mapOf(
            "version" to project.version,
            "kotlin" to libs.versions.kotlin.get(),
            "koin" to libs.versions.koin.get(),
            "kaml" to libs.versions.kaml.get(),
        )
        inputs.properties(props)
        filesMatching("plugin.yml") { expand(props) }
    }

    runServer {
        minecraftVersion("1.21.11")
    }
}
