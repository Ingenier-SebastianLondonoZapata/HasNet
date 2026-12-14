dependencies {
    api(project(":aplicacion"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("com.google.zxing:core:3.5.4")
    runtimeOnly("com.mysql:mysql-connector-j")
}
