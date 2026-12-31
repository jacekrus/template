plugins {
    java
    jacoco
    checkstyle
    id("org.springframework.boot") version "4.2.0"
    id("com.diffplug.spotless") version "8.12.0"
}
group = "com.example"
version = "0.1.0-SNAPSHOT"
java { toolchain { languageVersion = JavaLanguageVersion.of(25) } }
repositories { mavenCentral() }

val integrationTest by sourceSets.creating
val codegen by sourceSets.creating
sourceSets.main { java.srcDir("src/generated/jooq") }
integrationTest.compileClasspath += sourceSets.main.get().output
integrationTest.runtimeClasspath += sourceSets.main.get().output
configurations[integrationTest.implementationConfigurationName].extendsFrom(configurations.testImplementation.get())
configurations[integrationTest.runtimeOnlyConfigurationName].extendsFrom(configurations.testRuntimeOnly.get())

dependencies {
    val boot = platform("org.springframework.boot:spring-boot-dependencies:4.2.0")
    implementation(boot)
    implementation(platform("org.springframework.modulith:spring-modulith-bom:2.2.0"))
    listOf("webmvc", "validation", "jooq", "flyway", "security-oauth2-resource-server", "actuator")
        .forEach { implementation("org.springframework.boot:spring-boot-starter-" + it) }
    implementation("org.springframework.modulith:spring-modulith-api")
    implementation("org.apache.commons:commons-lang3")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.3.1")
    runtimeOnly("org.postgresql:postgresql")
    runtimeOnly("org.flywaydb:flyway-database-postgresql")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.modulith:spring-modulith-starter-test")
    testImplementation("com.tngtech.archunit:archunit-junit5:1.4.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    add(integrationTest.implementationConfigurationName, "org.testcontainers:testcontainers-postgresql")
    add(codegen.implementationConfigurationName, boot)
    listOf("org.jooq:jooq-codegen", "org.flywaydb:flyway-database-postgresql",
        "org.postgresql:postgresql", "org.testcontainers:testcontainers-postgresql")
        .forEach { add(codegen.implementationConfigurationName, it) }
}
tasks.withType<Test>().configureEach { useJUnitPlatform() }
val integrationChecks = tasks.register<Test>("integrationTest") {
    group = "verification"
    testClassesDirs = integrationTest.output.classesDirs
    classpath = integrationTest.runtimeClasspath
    shouldRunAfter(tasks.test)
}
tasks.check { dependsOn(integrationChecks) }
tasks.jacocoTestReport { dependsOn(tasks.test); reports { xml.required = true } }
jacoco { toolVersion = "0.8.14" }
tasks.register<JavaExec>("generateJooq") {
    group = "build"
    description = "Apply migrations to a disposable PostgreSQL database and regenerate the jOOQ sources"
    classpath = codegen.runtimeClasspath
    mainClass = "GenerateJooq"
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
}
spotless {
    java {
        target("src/main/**/*.java", "src/test/**/*.java", "src/integrationTest/**/*.java", "src/codegen/**/*.java")
        googleJavaFormat("1.30.0")
    }
}
checkstyle { toolVersion = "10.26.1" }
tasks.withType<Checkstyle>().configureEach { exclude("**/generated/**") }
tasks.bootJar { archiveFileName = "application.jar" }

