group = "omnibox.springframework"

dependencies {
    implementation(libs.spring.boot.starter)
    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.apache.commons.lang3)

    compileOnly(libs.bundles.lombokWithMapstruct)
    annotationProcessor(libs.bundles.lombokWithMapstruct.annotationprocessor)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.assertj)
}

tasks.withType<Test> {
    useJUnitPlatform()
}