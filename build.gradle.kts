plugins {
    application
    jacoco
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 17
}

group = "ca.uqac.lif"
version = "0.10-SNAPSHOT"

repositories {
    mavenCentral()

    // Download specific JARs from GitHub by interpreting it as an Ivy repository
    ivy {
        url = uri("https://github.com/")
        patternLayout {
            // Example URLs:
            // https://github.com/liflab/petitpoucet/releases/download/v2.3.3/petitpoucet-core-2.3.3.jar
            // https://github.com/liflab/petitpoucet/releases/download/v2.3.3/petitpoucet-functions-2.3.3.jar
            // https://github.com/liflab/json-lif/releases/download/v1.6.4/json-lif-1.6.4.jar
            // https://github.com/sylvainhalle/Bullwinkle/releases/download/v1.4.7/bullwinkle-1.4.7.jar
            artifact("/[orgPath]/releases/download/v[revision]/[module]-[revision].[ext]")
        }
        metadataSources { artifact() }
        content {
            includeGroup("liflab.petitpoucet")
            includeGroup("liflab.json-lif")
            includeGroup("sylvainhalle.Bullwinkle")
        }
    }
}

application {
    mainClass = "ca.uqac.lif.textidote.Main"
}

dependencies {
    implementation("sylvainhalle.Bullwinkle:bullwinkle:1.4.7")
    implementation("liflab.json-lif:json-lif:1.6.4")
    implementation("liflab.petitpoucet:petitpoucet-core:2.3.3")
    implementation("liflab.petitpoucet:petitpoucet-functions:2.3.3")

    implementation("org.languagetool:language-all:6.8")
    // LanguageTool logging controls
    runtimeOnly("org.slf4j:slf4j-jdk14:2.0.18")

    // Modern JUnit test harness
    testImplementation(platform("org.junit:junit-bom:6.0.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    // Support old-style JUnit 3 and JUnit 4 tests
    testImplementation("junit:junit:4.13.2")
    testRuntimeOnly("org.junit.vintage:junit-vintage-engine")
}

tasks.test {
    useJUnitPlatform()
    // Minimum needed to load all languages for testing
    maxHeapSize = "1g"
    // Needed for JNA <- Hunspell <- LanguageTool
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
}
