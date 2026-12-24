plugins {
    id("java-library")
}

dependencies {
    api(project(":modules:common"))
    api(project(":modules:file"))

    api(libs.bundles.spring.boot.starters.common)
    api(libs.bundles.spring.boot.starters.security)
    implementation(libs.keycloak.admin.client)
    implementation(libs.spring.boot.starter.restclient)
    api(libs.mapstruct)

    compileOnly(libs.lombok)
    compileOnly(libs.springdoc.openapi.starter.webmvc.ui)

    annotationProcessor(libs.lombok)
    annotationProcessor(libs.bundles.mapstruct.processors)

    testCompileOnly(libs.lombok)

    testAnnotationProcessor(libs.lombok)
    testAnnotationProcessor(libs.bundles.mapstruct.processors)

    testImplementation(libs.bundles.spring.boot.test.common)
    testImplementation(libs.bundles.spring.boot.test.security)
}
