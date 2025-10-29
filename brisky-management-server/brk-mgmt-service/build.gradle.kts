dependencies {
    implementation(project(":brk-mgmt-common"))
    implementation(project(":omnibox-boot-core-interface"))
    implementation(project(":omnibox-boot-core-security"))

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.tx)
    implementation(libs.spring.context)
    implementation(libs.apache.commons.csv)
    implementation(libs.apache.commons.lang3)
    implementation(libs.org.apache.poi.ooxml)
    implementation(libs.org.apache.poi.scratchpad)

    compileOnly(libs.bundles.lombokWithMapstruct)
    annotationProcessor(libs.bundles.lombokWithMapstruct.annotationprocessor)
}

