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
    implementation(libs.spring.boot.starter.web)
    implementation(libs.http.client5)

    implementation(libs.micrometer.tracing.bridge)

    compileOnly(libs.bundles.lombokWithMapstruct)
    annotationProcessor(libs.bundles.lombokWithMapstruct.annotationprocessor)

    annotationProcessor(libs.bundles.springConfiguration.annotationprocessor)

    testImplementation(libs.bundles.unitTestTools)
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.cloud.contract.wiremock)
}

tasks.withType<Test> {
    useJUnitPlatform()
}