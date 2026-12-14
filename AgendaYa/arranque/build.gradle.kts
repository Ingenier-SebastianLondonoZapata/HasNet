plugins {
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":adaptadores"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("agendaya.jar")
}
