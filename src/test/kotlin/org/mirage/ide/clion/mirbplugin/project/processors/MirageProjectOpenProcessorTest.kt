package org.mirage.ide.clion.mirbplugin.project.processors

import com.intellij.openapi.project.ex.ProjectManagerEx
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.projectImport.ProjectOpenProcessor
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.mirage.ide.clion.mirbplugin.project.MirageProjectSettingsManager
import java.nio.file.Files
import java.nio.file.Path


class MirageProjectOpenProcessorTest : BasePlatformTestCase() {
    @Test
    fun testValidProjectIsResolvedAndOpened() {
        val projectDir = copyFixtureProject("valid")
        val virtualDir = refreshAndFind(projectDir)

        val processor = ProjectOpenProcessor.getImportProvider(virtualDir)
        assertInstanceOf(processor, MirageProjectOpenProcessor::class.java)

        val project = runBlocking {
            processor!!.openProjectAsync(virtualDir, null, true)
        }
        val openedProject = requireNotNull(project)
        try {
            val settings = MirageProjectSettingsManager.getInstance(openedProject).settings
            assertEquals(projectDir, settings.projectPath)
            assertEquals("sample-app", settings.projectName)
            assertEquals("1.2.3", settings.projectVersion)
            assertEquals("out/build", settings.projectBuildDirectory)
        } finally {
            ProjectManagerEx.getInstanceEx().forceCloseProject(openedProject, true)
        }
    }

    @Test
    fun testMissingSectionProjectIsRejected() {
        assertProcessorRejected("missing-section")
    }

    @Test
    fun testMissingNameProjectIsRejected() {
        assertProcessorRejected("missing-name")
    }

    @Test
    fun testMissingVersionProjectIsRejected() {
        assertProcessorRejected("missing-version")
    }

    @Test
    fun testInvalidTomlProjectIsRejected() {
        assertProcessorRejected("invalid-toml")
    }

    private fun assertProcessorRejected(fixtureName: String) {
        val projectDir = copyFixtureProject(fixtureName)
        val virtualDir = refreshAndFind(projectDir)

        val processor = ProjectOpenProcessor.getImportProvider(virtualDir)
        assertFalse(
            "MirageProjectOpenProcessor must reject fixture '$fixtureName', actual processor: ${processor?.javaClass?.name}",
            processor is MirageProjectOpenProcessor,
        )
    }

    private fun copyFixtureProject(fixtureName: String): Path {
        val sourceDir = Path.of(testDataPath, fixtureName)
        val targetDir = Files.createTempDirectory("mirage-open-$fixtureName-")

        Files.walk(sourceDir).use { stream ->
            stream.forEach { sourcePath ->
                val relativePath = sourceDir.relativize(sourcePath)
                val targetPath = targetDir.resolve(relativePath.toString())
                if (Files.isDirectory(sourcePath)) {
                    Files.createDirectories(targetPath)
                } else {
                    Files.createDirectories(targetPath.parent)
                    Files.copy(sourcePath, targetPath)
                }
            }
        }

        return targetDir
    }

    private fun refreshAndFind(projectDir: Path) =
        LocalFileSystem.getInstance().refreshAndFindFileByNioFile(projectDir)
            ?: error("Failed to find VirtualFile for '$projectDir'")

    override fun getTestDataPath(): String =
        Path.of("").toAbsolutePath().resolve("src/test/resources/open-projects").toString()
}
