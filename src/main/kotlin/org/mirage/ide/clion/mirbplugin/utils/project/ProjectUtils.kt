package org.mirage.ide.clion.mirbplugin.utils.project

import org.mirage.ide.clion.mirbplugin.project.exceptions.ProjectFileParseException
import org.mirage.ide.clion.mirbplugin.mirb.ProjectInfo
import org.tomlj.Toml
import java.nio.file.Path
import java.nio.file.Files

class ProjectUtils {
    companion object {
        fun getProjectInfoFilePath(projectPath : Path) : Path{
            return projectPath.resolve("Project.toml")
        }
        fun containsProjectInfoFile(projectPath : Path) : Boolean {
            return Files.exists(projectPath.resolve("Project.toml"))
        }
        fun parseProjectFile(projectPath : Path) : ProjectInfo {
            val filePath = getProjectInfoFilePath(projectPath)
            Files.newBufferedReader(filePath).use { reader ->
                val result = Toml.parse(reader)
                if (result.hasErrors()) {
                    val message = result.errors().joinToString("\n") { it.toString() }
                    throw ProjectFileParseException("Failed to parse TOML file '$filePath':\n$message")
                }

                val project = result.getTable("Project")
                    ?: throw ProjectFileParseException("Missing [Project] section in '$filePath'")

                val name = project.getString("name")
                    ?: throw ProjectFileParseException("Missing Project.name in '$filePath'")

                val version = project.getString("version")
                    ?: throw ProjectFileParseException("Missing Project.version in '$filePath'")

                val buildDir = project.getString("buildDir") ?: "build"

                return ProjectInfo(
                    name = name,
                    version = version,
                    buildDir = buildDir
                )
            }
        }
    }
}
