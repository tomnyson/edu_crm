dependencies {
    implementation(project(":brk-mgmt-common"))
    implementation(project(":omnibox-boot-core-interface"))
    implementation(project(":omnibox-boot-core-security"))

    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.apache.commons.collections4)
    implementation(libs.apache.commons.lang3)
    // implementation(libs.io.hypersistence)

    compileOnly(libs.bundles.lombokWithMapstruct)
    annotationProcessor(libs.bundles.lombokWithMapstruct.annotationprocessor)
    annotationProcessor(libs.bundles.jpamodelgen.annotationprocessor)
}

