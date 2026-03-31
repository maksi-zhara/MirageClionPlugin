package org.mirage.ide.clion.mirbplugin.project.processors

import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.projectImport.ProjectOpenProcessor
import org.jetbrains.annotations.Nls
import org.mirage.ide.clion.mirbplugin.project.MirageProjectBuilder
import org.mirage.ide.clion.mirbplugin.project.MirageProjectSettingsManager
import org.mirage.ide.clion.mirbplugin.project.exceptions.ProjectFileParseException
import org.mirage.ide.clion.mirbplugin.project.exceptions.ProjectOpenException
import org.mirage.ide.clion.mirbplugin.utils.project.ProjectUtils
import java.nio.file.Path

class MirageProjectOpenProcessor : ProjectOpenProcessor() {
    private val log = Logger.getInstance(MirageProjectOpenProcessor::class.java)

    override val name: @Nls String
        get() = "Mirage Processor"

    override fun canOpenProject(file: VirtualFile): Boolean {
        val isExists = ProjectUtils.containsProjectInfoFile(Path.of(file.path))
        if (!isExists) return false

        try {
            ProjectUtils.parseProjectFile(Path.of(file.path))
            return true
        } catch (e: ProjectFileParseException) {
            log.warn("Invalid Mirage project file under '${file.path}': ${e.message}")
            return false
        } catch (e: Exception) {
            log.error("Failed to validate Mirage project under '${file.path}'", e)
            return false
        }
    }

    override suspend fun openProjectAsync(
        virtualFile: VirtualFile,
        projectToClose: Project?,
        forceOpenInNewFrame: Boolean
    ): Project? {
        val pm = ProjectManager.getInstance();
        if (projectToClose != null && projectToClose != pm.defaultProject) {
            pm.closeAndDispose(projectToClose);
        }

        return try {
            createProject(virtualFile)
        } catch (e: ProjectFileParseException) {
            log.warn("Failed to open Mirage project from '${virtualFile.path}': ${e.message}")
            null
        } catch (e: ProjectOpenException) {
            log.warn("Failed to initialize Mirage project from '${virtualFile.path}': ${e.message}")
            null
        } catch (e: Exception) {
            log.error("Unexpected error while opening Mirage project from '${virtualFile.path}'", e)
            null
        }
    }

    fun createProject(projectFile : VirtualFile) : Project? {
        val projectBuilder = MirageProjectBuilder()
        val projectInfo = ProjectUtils.parseProjectFile(Path.of(projectFile.path))
        val project = projectBuilder.createProject(projectInfo.name, projectFile.path)
            ?: throw ProjectOpenException("Project builder returned null for '${projectFile.path}'")

        val projSettings = MirageProjectSettingsManager.getInstance(project).settings
        projSettings.projectPath = Path.of(projectFile.path)
        projSettings.projectName = projectInfo.name
        projSettings.projectVersion = projectInfo.version
        projSettings.projectBuildDirectory = projectInfo.buildDir
        return project
    }
}
