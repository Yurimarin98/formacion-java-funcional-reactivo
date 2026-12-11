group = "com.ias.seguros.cotizador.reactivo"
version = "1.0.0-SNAPSHOT"

dependencies {
    implementation(project(":cotizador:cotizador-dominio"))
    implementation(platform("io.projectreactor:reactor-bom:2025.0.7"))
    implementation("io.projectreactor:reactor-core")
    implementation("org.slf4j:slf4j-api:2.0.18")

    testImplementation(platform("io.projectreactor:reactor-bom:2025.0.7"))
    testImplementation("io.projectreactor:reactor-test")
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testRuntimeOnly("ch.qos.logback:logback-classic:1.5.34")
}