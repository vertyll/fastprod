plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

dependencies {
    implementation(project(":modules:security"))
    implementation(project(":modules:employee"))
    implementation(project(":modules:user"))
    implementation(project(":modules:translation"))

    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.actuator)

    implementation(libs.spring.boot.starter.flyway)
    implementation(libs.flyway.database.postgresql)

    implementation(libs.springdoc.openapi.starter.webmvc.ui)
    implementation(libs.mapstruct)

    compileOnly(libs.lombok)

    runtimeOnly(libs.postgresql)
    developmentOnly(libs.spring.boot.devtools)

    annotationProcessor(libs.lombok)
    annotationProcessor(libs.bundles.mapstruct.processors)

    testCompileOnly(libs.lombok)

    testAnnotationProcessor(libs.lombok)

    testImplementation(libs.bundles.test.starters)
    testImplementation(libs.spring.boot.starter.security.oauth2.client)
    testImplementation(libs.bundles.testcontainers)
    testImplementation(libs.archunit.junit5)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("fastprod-backend.jar")
}

tasks.named<Jar>("jar") {
    enabled = false
}

// The description of the API that a test writes out, for the linter; an output, so that the build cache keeps it.
tasks.test {
    outputs.dir(layout.buildDirectory.dir("openapi"))
}
