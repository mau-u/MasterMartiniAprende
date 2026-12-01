plugins {
    java
    id("org.springframework.boot") version "3.5.16" apply false
    id("io.spring.dependency-management") version "1.1.7" apply false
    jacoco
}

allprojects {
    group = "cl.mastermartini"
    version = "1.0.0"
    repositories { mavenCentral() }
}

subprojects {
    tasks.withType<Test>().configureEach { useJUnitPlatform() }
    plugins.withId("java") {
        extensions.configure<JavaPluginExtension> {
            toolchain.languageVersion.set(JavaLanguageVersion.of(21))
        }
    }
}
