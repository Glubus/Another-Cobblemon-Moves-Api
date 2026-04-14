plugins {
    id("fabric-loom") version "1.7.4"
    kotlin("jvm") version "2.0.21"
}

val minecraftVersion = "1.21.1"
val fabricLoaderVersion = "0.16.9"
val fabricApiVersion = "0.110.0+1.21.1"
val fabricKotlinVersion = "1.12.3+kotlin.2.0.21"
val cobblemonVersion = "1.6.1"
val modId = "cobblemon_moves_api"

group = "net.osef"
version = "1.0.0"

repositories {
    maven("https://maven.fabricmc.net/")
    maven("https://dl.cobblemon.com/maven")
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:$fabricLoaderVersion")
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
    modImplementation("net.fabricmc:fabric-language-kotlin:$fabricKotlinVersion")
    modImplementation("com.cobblemon:fabric:${cobblemonVersion}+1.21.1-SNAPSHOT")
}

kotlin {
    jvmToolchain(21)
}
