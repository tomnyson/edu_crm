import io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension

group = "omnibox.springframework"

plugins {
    id("io.spring.dependency-management")
}

the<DependencyManagementExtension>().apply {
    imports {
        mavenBom(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES)
    }
}

dependencies {
    implementation(project(":omnibox-boot-core-adapter"))
    implementation(project(":omnibox-boot-core-interface"))

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.apache.commons.lang3)
    implementation(libs.jakarta.servlet.api)
    implementation(libs.jjwt.api)

    runtimeOnly(libs.bundles.jjwt.runtime)

    compileOnly(libs.bundles.lombokWithMapstruct)
    annotationProcessor(libs.bundles.lombokWithMapstruct.annotationprocessor)

    annotationProcessor(libs.bundles.springConfiguration.annotationprocessor)

    testImplementation(libs.bundles.unitTestTools)
    testImplementation(libs.spring.boot.starter.test)
}

tasks.withType<Test> {
    useJUnitPlatform()
}