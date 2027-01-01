plugins {
    id("com.gradleup.shadow")
    id("io.papermc.hangar-publish-plugin")
    id("com.modrinth.minotaur")
}

val modName = project.property("mod_name") as String
val modDescription = project.property("mod_description") as String

dependencies {
    implementation(project(":common"))
    implementation(project(":platform"))
    implementation(project(":platform:spigot"))
    implementation(project(":platform:bungeecord"))
    implementation(project(":platform:velocity"))

    compileOnly("org.spigotmc:spigot-api:1.21-R0.1-SNAPSHOT")
    compileOnly("net.md-5:bungeecord-api:1.21-R0.5-SNAPSHOT")
    compileOnly("com.velocitypowered:velocity-api:3.5.1")
    annotationProcessor("com.velocitypowered:velocity-api:3.5.1")
}

tasks {
    processResources {
        val props = mapOf(
            "version" to project.version.toString(),
            "name" to modName,
            "description" to modDescription
        )
        inputs.properties(props)

        filesMatching(listOf("plugin.yml", "paper-plugin.yml")) {
            expand(props)
        }
    }

    shadowJar {
        manifest {
            attributes(
                mapOf(
                    "paperweight-mappings-namespace" to "mojang"
                )
            )
        }

        minimize {
            exclude(dependency("me.lucaaa:.*"))
        }

        exclude("com/google/**", "org/jspecify/**")
        archiveClassifier.set("")
        destinationDirectory.set(rootProject.layout.buildDirectory.dir("libs"))
    }

    assemble {
        dependsOn(shadowJar)
    }

    register("publishToSites") {
        dependsOn(publishAllPublicationsToHangar)
        dependsOn(modrinth)
    }
}

val data = rootProject.extra.get("releaseInfo") as ReleaseData

hangarPublish {
    publications.register("plugin") {
        version = project.version as String
        id = "AdvancedLinks"
        channel = "Release"
        changelog = data.body

        apiKey = System.getenv("HANGAR_KEY")

        platforms {
            paper {
                jar = tasks.shadowJar.flatMap { it.archiveFile }
                platformVersions = (data.versions + data.versions26 + data.versions264).distinct()
                dependencies {
                    hangar("PlaceholderAPI") {
                        required = false
                    }
                }
            }

            velocity {
                jar = tasks.shadowJar.flatMap { it.archiveFile }
                platformVersions = listOf("3.5.1", "4.0.0", "4.1.0", "4.1.1", "4.2.0", "4.2.1", "4.3.0", "4.3.1", "4.4.0", "4.4.1", "4.4.2")
            }
        }
    }
}

modrinth {
    token.set(System.getenv("MODRINTH_TOKEN"))
    projectId.set(data.modrinthId)
    versionNumber.set(project.version as String)
    uploadFile.set(tasks.shadowJar)
    gameVersions.addAll(data.versions)
    gameVersions.addAll(data.versions26)
    gameVersions.addAll(data.versions264)
    loaders.addAll("spigot", "paper", "purpur", "folia", "bungeecord", "velocity")

    versionName = data.name
    changelog = data.body

    dependencies {
        optional.project("placeholderapi")
    }
}
