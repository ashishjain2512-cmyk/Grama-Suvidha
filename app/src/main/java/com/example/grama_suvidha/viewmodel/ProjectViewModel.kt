package com.example.grama_suvidha.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.grama_suvidha.data.IssueReport
import com.example.grama_suvidha.data.ProjectEntity
import com.example.grama_suvidha.repository.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ProjectViewModel(private val repository: ProjectRepository) : ViewModel() {

    // Live stream of project data for the UI to observe
    val projectList: Flow<List<ProjectEntity>> = repository.allProjects

    init {
        // Trigger the initial data load as soon as the ViewModel is created
        viewModelScope.launch {
            repository.loadInitialDataIfEmpty()
        }
    }

    fun getProjectDetails(projectId: String): Flow<ProjectEntity> {
        return repository.getProjectDetails(projectId)
    }

    fun reportIssue(projectId: String, description: String) {
        viewModelScope.launch {
            val report = IssueReport(
                projectId = projectId,
                issueText = description,
                dateReported = System.currentTimeMillis().toString()
            )
            repository.submitIssue(report)
        }
    }
}

// Boilerplate code required to pass the Repository into the ViewModel
class ProjectViewModelFactory(private val repository: ProjectRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProjectViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProjectViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}