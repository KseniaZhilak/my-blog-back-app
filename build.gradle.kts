plugins {
    java
    war
}

group = "ru.practicum"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

val springVersion = "6.2.19"
val springDataVersion = "2025.0.13"
val junitVersion = "5.14.5"
val jacksonVersion = "2.22.4"
val postgresVersion = "42.7.15"
val lombokVersion = "1.18.46"
val servletApiVersion = "6.0.0"
val hibernateValidatorVersion = "8.0.3.Final"
val assertjVersion = "3.27.7"
val mockitoVersion = "5.20.0"
val jsonPathVersion = "2.10.0"
val mapstructVersion = "1.6.3"
val lombokMapstructBindingVersion = "0.2.0"
val slf4jVersion = "2.0.16"
val logbackVersion = "1.5.18"

dependencies {
    // BOM-ы: версии отдельных модулей берутся из них
    implementation(platform("org.springframework:spring-framework-bom:$springVersion"))
    implementation(platform("org.springframework.data:spring-data-bom:$springDataVersion"))
    implementation(platform("com.fasterxml.jackson:jackson-bom:$jacksonVersion"))
    testImplementation(platform("org.junit:junit-bom:$junitVersion"))

    implementation("org.springframework:spring-webmvc")
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    implementation("org.springframework:spring-aop")
    implementation("org.aspectj:aspectjweaver:1.9.22.1")

    implementation("org.slf4j:slf4j-api:$slf4jVersion")
    runtimeOnly("ch.qos.logback:logback-classic:$logbackVersion")

    implementation("org.springframework.data:spring-data-jdbc")
    implementation("org.hibernate.validator:hibernate-validator:$hibernateValidatorVersion")

    implementation("org.postgresql:postgresql:$postgresVersion")

    providedCompile("jakarta.servlet:jakarta.servlet-api:$servletApiVersion")

    compileOnly("org.projectlombok:lombok:$lombokVersion")
    annotationProcessor("org.projectlombok:lombok:$lombokVersion")
    testRuntimeOnly("com.h2database:h2:2.3.232")
    testCompileOnly("org.projectlombok:lombok:$lombokVersion")
    testAnnotationProcessor("org.projectlombok:lombok:$lombokVersion")

    implementation("org.mapstruct:mapstruct:$mapstructVersion")
    annotationProcessor("org.mapstruct:mapstruct-processor:$mapstructVersion")
    annotationProcessor("org.projectlombok:lombok-mapstruct-binding:$lombokMapstructBindingVersion")

    testImplementation("org.springframework:spring-test")
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.assertj:assertj-core:$assertjVersion")
    testImplementation("org.mockito:mockito-junit-jupiter:$mockitoVersion")
    testImplementation("com.jayway.jsonpath:json-path:$jsonPathVersion")
    testImplementation("org.hamcrest:hamcrest:3.0")
    testRuntimeOnly("org.glassfish.expressly:expressly:5.0.0")

}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
    options.compilerArgs.add("-Amapstruct.defaultComponentModel=spring")
}

tasks.test {
    useJUnitPlatform()
}

tasks.war {
    archiveFileName = "my-blog-back-app.war"
}
