dependencies {
    implementation(project(":omnibox-boot-core-interface"))

    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.web)
    implementation(libs.apache.commons.collections4)
    implementation(libs.apache.commons.csv)
    implementation(libs.apache.commons.lang3)
    implementation(libs.org.apache.poi.ooxml)
    implementation(libs.org.apache.poi.scratchpad)

    compileOnly(libs.bundles.lombokWithMapstruct)
    annotationProcessor(libs.bundles.lombokWithMapstruct.annotationprocessor)
}

