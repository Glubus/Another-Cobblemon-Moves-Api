plugins {
    id("java-library")
    id("net.neoforged.moddev")
    kotlin("jvm")
}

val minecraftVersion: String by project
val neoforgeVersion: String by project
val cobblemonVersion: String by project
val kotlinForForgeVersion: String by project
val modId: String = "cobblemon_moves_api"

group = "net.osef"
version = "1.0.0"

neoForge {
    version = neoforgeVersion

    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
}

dependencies {
    implementation("thedarkcolour:kotlinforforge-neoforge:$kotlinForForgeVersion")
    implementation("com.cobblemon:neoforge:$cobblemonVersion+1.21.1-SNAPSHOT")
}

kotlin {
    jvmToolchain(21)
}
