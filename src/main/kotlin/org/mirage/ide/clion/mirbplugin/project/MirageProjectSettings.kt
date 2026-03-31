package org.mirage.ide.clion.mirbplugin.project

import java.nio.file.Path

class MirageProjectSettings {
    var projectName : String = ""
    var projectVersion : String = ""
    var projectPath : Path = Path.of("")
    var projectBuildDirectory : String = ""
}