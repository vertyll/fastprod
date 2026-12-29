plugins {
    id("java-library")
}

dependencies {
    api(project(":modules:common"))

    api(libs.bundles.spring.boot.starters.common)
    implementation(libs.icu4j)
    implementation(libs.poi.ooxml)

    compileOnly(libs.lombok)
    compileOnly(libs.springdoc.openapi.starter.webmvc.ui)

    annotationProcessor(libs.lombok)

    testCompileOnly(libs.lombok)

    testAnnotationProcessor(libs.lombok)

    testImplementation(libs.bundles.spring.boot.test.common)
}
