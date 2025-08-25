plugins {
    id("org.springframework.boot") version "3.2.5"
    id("io.spring.dependency-management")
    id("application")
}

application {
    mainClass.set("com.laba.Main")
}

dependencies {
//    implementation(project(":controller"))
//    implementation(project(":service"))
//    implementation(project(":dao"))
//    implementation(project(":entity"))
//    implementation(project(":dto"))

    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    runtimeOnly("com.h2database:h2")
    //runtimeOnly("org.postgresql:postgresql")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    implementation("org.flywaydb:flyway-core")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    implementation("jakarta.persistence:jakarta.persistence-api")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}