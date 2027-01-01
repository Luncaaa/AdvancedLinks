plugins {
    id("net.neoforged.moddev") version("latest.release")
    id("me.modmuss50.mod-publish-plugin")
    id("com.gradleup.shadow")
}

fun prop(name: String) = project.property(name) as String
val modId = prop("mod_id")

base {
    archivesName.set("${prop("mod_name")}-mod-26.1-26.3")
}

repositories {
    maven("https://maven.fabricmc.net/")
    maven("https://maven.neoforged.net/releases")
    maven("https://maven.minecraftforge.net/") {
        content { includeGroup("net.minecraftforge") }
    }
}

neoForge {
    version = prop("neo_version")

    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
}

dependencies {
    implementation(project(":common"))
    shadowBundle(project(":common"))

    compileOnly("net.fabricmc:fabric-loader:${prop("loader_version")}")
    compileOnly("net.fabricmc.fabric-api:fabric-api:${prop("fabric_version")}")
    implementation("eu.pb4:placeholder-api:${prop("placeholder_api_version")}")

    val forge = prop("forge_full_version")
    compileOnly("net.minecraftforge:forge:$forge:universal") { isTransitive = false }
    compileOnly("net.minecraftforge:fmlcore:$forge") { isTransitive = false }
    compileOnly("net.minecraftforge:fmlloader:$forge") { isTransitive = false }
    compileOnly("net.minecraftforge:javafmllanguage:$forge") { isTransitive = false }
    compileOnly("net.minecraftforge:eventbus:7.0.7") { isTransitive = false }
    compileOnly("net.minecraftforge:forgespi:8.0.0") { isTransitive = false }
}

tasks {
    processResources {
        val props = listOf(
            "mod_id", "mod_name", "mod_description", "mod_license",
            "minecraft_min_version", "minecraft_max_version", "neo_version", "forge_version",
            "fabric_version", "loader_version", "placeholder_api_version"
        ).associateWith { prop(it) } + mapOf(
            "version" to project.version.toString()
        )

        inputs.properties(props)

        filesMatching(listOf("fabric.mod.json", "META-INF/neoforge.mods.toml", "META-INF/mods.toml")) {
            expand(props)
        }
    }

    compileJava {
        options.encoding = "UTF-8"
        options.release = 25
    }

    jar {
        archiveClassifier.set("raw")
        destinationDirectory.set(layout.buildDirectory.dir("devlibs"))

        manifest {
            attributes("Automatic-Module-Name" to "$group.$modId")
        }
    }

    shadowJar {
        archiveClassifier.set("")
        destinationDirectory.set(rootProject.layout.buildDirectory.dir("libs"))
        configurations = listOf(project.configurations.named("shadowBundle").get())
        // Use local variable to prevent script reference and make shadowJar work with Gradle configuration cache.
        val licenseSuffix = modId
        from("LICENSE") {
            rename { "${it}_$licenseSuffix" }
        }

        exclude("com/google/**", "org/jspecify/**")
        relocate("net.kyori", "shaded.net.kyori")
        mergeServiceFiles()
    }

    build {
        dependsOn(shadowJar)
    }
}

val data = rootProject.extra.get("releaseInfo") as ReleaseData
publishMods {
    file = tasks.shadowJar.flatMap { it.archiveFile }
    displayName = data.name
    changelog = data.body
    type = STABLE
    modLoaders.addAll("fabric", "quilt", "neoforge", "forge")

    modrinth {
        accessToken = System.getenv("MODRINTH_TOKEN")
        projectId = data.modrinthId
        minecraftVersions.addAll(data.versions26)

        requires("fabric-api")
        optional("placeholder-api")
    }

    curseforge {
        accessToken = System.getenv("CURSEFORGE_TOKEN")
        projectId = data.curseId
        minecraftVersions.addAll(data.versions26)

        javaVersions.add(JavaVersion.VERSION_25)

        client = false
        server = true

        requires("fabric-api")
        optional("text-placeholder-api")
    }
}