package org.mirage.ide.clion.mirbplugin.project

import com.intellij.ide.util.projectWizard.ProjectBuilder
import com.intellij.openapi.module.ModifiableModuleModel
import com.intellij.openapi.module.Module
import com.intellij.openapi.project.Project
import com.intellij.openapi.roots.ui.configuration.ModulesProvider

class MirageProjectBuilder : ProjectBuilder(){
    override fun commit(
        project: Project,
        model: ModifiableModuleModel?,
        modulesProvider: ModulesProvider?
    ): List<Module> {
        return emptyList()
    }
}