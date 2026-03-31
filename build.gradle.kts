plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.1.20"
    id("org.jetbrains.intellij.platform") version "2.10.2"
}

import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.testing.Test

group = "org.mirage.ide.clion"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation("junit:junit:4.13.2")
    testRuntimeOnly("junit:junit:4.13.2")

    intellijPlatform {
        local("/home/maksimka/.local/share/JetBrains/Toolbox/apps/clion")
        bundledPlugin("com.intellij.clion"
        )
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)
    }
    implementation("org.tomlj:tomlj:1.1.1")
    testImplementation("org.opentest4j:opentest4j:1.3.0")
}

tasks {
    val testSourceSet = the<SourceSetContainer>()["test"]
    val baseTestTask = named<Test>("test")

    test {
        useJUnit()
    }

    register<Test>("testProjectUtils") {
        description = "Runs ProjectUtils unit tests."
        group = "verification"
        useJUnit()
        testClassesDirs = testSourceSet.output.classesDirs
        classpath = testSourceSet.runtimeClasspath
        filter {
            includeTestsMatching("org.mirage.ide.clion.mirbplugin.utils.project.ProjectUtilsTest")
        }
    }

    register<Test>("testMirageOpenProcessor") {
        val baseTest = baseTestTask.get()
        description = "Runs MirageProjectOpenProcessor platform tests."
        group = "verification"
        useJUnit()
        baseTest.copyTo(this)
        testClassesDirs = baseTest.testClassesDirs
        classpath = baseTest.classpath
        filter {
            includeTestsMatching("org.mirage.ide.clion.mirbplugin.project.processors.MirageProjectOpenProcessorTest")
        }
    }

    register<Test>("testPluginTests") {
        val baseTest = baseTestTask.get()
        description = "Runs all plugin tests."
        group = "verification"
        useJUnit()
        baseTest.copyTo(this)
        testClassesDirs = baseTest.testClassesDirs
        classpath = baseTest.classpath
        filter {
            includeTestsMatching("org.mirage.ide.clion.mirbplugin.utils.project.ProjectUtilsTest")
            includeTestsMatching("org.mirage.ide.clion.mirbplugin.project.processors.MirageProjectOpenProcessorTest")
        }
    }

    withType<JavaCompile> {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}
