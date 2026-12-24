plugins {
    id("java-library")
}

dependencies {
    api(project(":modules:common"))

    api(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.data.jpa)

    compileOnly(libs.lombok)

    annotationProcessor(libs.lombok)

    testCompileOnly(libs.lombok)

    testAnnotationProcessor(libs.lombok)

    testImplementation(libs.spring.boot.starter.webmvc.test)
}
