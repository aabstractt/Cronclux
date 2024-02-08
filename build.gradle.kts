import it.bitrule.plorex.script.ASpotlessPlugin
import it.bitrule.plorex.script.CommonPlugin
import it.bitrule.plorex.script.PublishPlugin

plugins {
    id("java")
    id("maven-publish")
    alias(libs.plugins.shadow)
    alias(libs.plugins.nukkitPluginYAML)
}

apply<ASpotlessPlugin>()
apply<PublishPlugin>()
apply<CommonPlugin>()
apply(plugin = "java")

dependencies {
    compileOnly(libs.commandapiNukkit.get())
    compileOnly(libs.plorexshared.get())
    compileOnly(libs.plorexserver.get())
    compileOnly(libs.annotations.get())
    compileOnly(libs.mongodb.get())
    //implementation(libs.mot.get())
    compileOnly(files("lib/nukkit-MOT-SNAPSHOT.jar"))

    compileOnly(libs.lombok.get())
    annotationProcessor(libs.lombok.get())

    testCompileOnly(libs.lombok.get())
    testAnnotationProcessor(libs.lombok.get())
}

tasks {
    named("build") {
        dependsOn(named("spotlessApply"))
    }
}

nukkit {
    main = "it.bitrule.cronclux.Cronclux"
    api = listOf("1.0.0")
    version = "${project.version}"
    authors = listOf("bitrule")
    description = "${findProperty("plugin-description")}"
    name = "${findProperty("plugin-name")}"

    softDepend = listOf("Cyrus")
}