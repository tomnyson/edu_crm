dependencies {
    implementation(project(":brk-mgmt-common"))
    implementation(project(":brk-mgmt-service"))
    implementation(project(":omnibox-boot-core-security"))
    implementation(project(":omnibox-boot-core-interface"))

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.springdoc.openapi.starter.webmvc.ui)

    compileOnly(libs.bundles.lombokWithMapstruct)
    annotationProcessor(libs.bundles.lombokWithMapstruct.annotationprocessor)

    implementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.security.test)
    testImplementation(libs.assertj)
}

