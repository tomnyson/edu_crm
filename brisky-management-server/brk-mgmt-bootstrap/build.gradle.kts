plugins {
    alias(libs.plugins.spring.boot)
}

val profile = System.getenv("SPRING_PROFILES_ACTIVE")

dependencies {
    implementation(project(":brk-mgmt-common"))
    implementation(project(":brk-mgmt-persistence"))
    implementation(project(":brk-mgmt-rest"))
    implementation(project(":brk-mgmt-service"))
    implementation(project(":omnibox-boot-core-security"))

    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.web)
    implementation(libs.springdoc.openapi.starter.webmvc.ui)

    runtimeOnly(libs.h2.db)
    runtimeOnly(libs.org.postgresql)
    runtimeOnly(libs.flyway)

    compileOnly(libs.bundles.lombokWithMapstruct)
    annotationProcessor(libs.bundles.lombokWithMapstruct.annotationprocessor)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.security.test)
    testImplementation(libs.assertj)
}

