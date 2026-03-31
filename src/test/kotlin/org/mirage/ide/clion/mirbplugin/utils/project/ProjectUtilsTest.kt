package org.mirage.ide.clion.mirbplugin.utils.project

import org.mirage.ide.clion.mirbplugin.mirb.ProjectInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.nio.file.Files

class ProjectUtilsTest {
    @Test
    fun `parseProjectFile parses valid project toml`() {
        val resource = javaClass.classLoader.getResource("project-fixtures/valid-project.toml")
        assertNotNull("Test fixture project-fixtures/valid-project.toml must exist", resource)

        val projectDir = Files.createTempDirectory("mirage-project-test")
        val projectFile = projectDir.resolve("Project.toml")
        resource.openStream().use { input ->
            Files.copy(input, projectFile)
        }

        val result = ProjectUtils.parseProjectFile(projectDir)

        assertEquals(
            ProjectInfo(
                name = "sample-app",
                version = "1.2.3",
                buildDir = "out/build",
            ),
            result,
        )
    }
}
