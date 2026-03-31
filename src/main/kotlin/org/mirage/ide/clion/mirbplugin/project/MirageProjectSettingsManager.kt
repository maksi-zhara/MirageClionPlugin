package org.mirage.ide.clion.mirbplugin.project

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.StoragePathMacros
import com.intellij.openapi.project.Project

@Service(Service.Level.PROJECT)
@State(name="MirageProjectSettingsManager", storages= [Storage(file = StoragePathMacros.WORKSPACE_FILE)])
class MirageProjectSettingsManager(val project : Project) : PersistentStateComponent<MirageProjectSettings> {
    var settings : MirageProjectSettings = MirageProjectSettings()

    override fun getState(): MirageProjectSettings {
        return settings
    }

    override fun loadState(p0: MirageProjectSettings) {
        settings = p0
    }

    companion object {
        fun getInstance(project: Project) : MirageProjectSettingsManager {
            return project.getService(MirageProjectSettingsManager::class.java)
        }
    }
}