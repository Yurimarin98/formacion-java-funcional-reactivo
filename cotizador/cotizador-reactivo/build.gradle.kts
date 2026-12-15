group = "com.ias.seguros.cotizador.reactivo"
version = "1.0.0-SNAPSHOT"

dependencies {
    implementation(project(":cotizador:cotizador-dominio"))
    implementation(platform("io.projectreactor:reactor-bom:2025.0.7"))
    implementation("io.projectreactor:reactor-core")
    implementation("org.slf4j:slf4j-api:2.0.18")

    testImplementation(platform("io.projectreactor:reactor-bom:2025.0.7"))
    testImplementation("io.projectreactor:reactor-test")
    testImplementation("io.projectreactor.tools:blockhound:1.0.10.RELEASE")
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:6.2.0-M1")
    testRuntimeOnly("ch.qos.logback:logback-classic:1.5.34")
}

tasks.test{
    jvmArgs(
        "-XX:+AllowRedefinitionToAddDeleteMethods",
        "-XX:+EnableDynamicAgentLoading",
        "--add-opens=java.base/java.lang=ALL-UNNAMED",
        "--add-opens=java.base/java.util=ALL-UNNAMED",
    )
}