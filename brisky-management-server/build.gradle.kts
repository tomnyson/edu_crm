plugins {
	java
	idea
	alias(libs.plugins.spring.boot) apply false
}

group = "brk.mgmt"
version = "0.0.1-SNAPSHOT"

val springBootVersion: Provider<String> = libs.versions.spring;

java {
	sourceCompatibility = JavaVersion.VERSION_17
}

allprojects {
	repositories {
		mavenCentral()
		mavenLocal()
	}

	configurations.all {
		resolutionStrategy.dependencySubstitution {
			substitute(module("org.springframework.boot:spring-boot-starter-logging"))
					.using(module("org.springframework.boot:spring-boot-starter-log4j2:${springBootVersion}"))
					.because("Using Log4j2 instead of Slf4j")

		}
	}
}

subprojects {
	apply {
        plugin("java")
        plugin("idea")
	}

	dependencies {
		implementation(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))
	}

	tasks.withType<JavaCompile> {
		options.compilerArgs.add("-Amapstruct.defaultComponentModel=spring")
		options.compilerArgs.add("-Amapstruct.unmappedTargetPolicy=ERROR")
	}

	tasks.withType<Test> {
		useJUnitPlatform()
	}
}
