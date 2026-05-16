package com.example.grama_suvidha.repository

import android.content.Context
import com.example.grama_suvidha.data.IssueReport
import com.example.grama_suvidha.data.ProjectDao
import com.example.grama_suvidha.data.ProjectEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray

class ProjectRepository(private val projectDao: ProjectDao, private val context: Context) {

    // Exposes the list of all projects directly from the database
    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    // Checks if the database is empty. If yes, parses JSON and inserts it.
    suspend fun loadInitialDataIfEmpty() {
        val currentProjects = projectDao.getAllProjects().first()
        if (currentProjects.isEmpty()) {
            // Read JSON file from assets
            val jsonString = context.assets.open("projects.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            val projectsList = mutableListOf<ProjectEntity>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                projectsList.add(
                    ProjectEntity(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        budget = obj.getString("budget"),
                        status = obj.getString("status"),
                        completionPercent = obj.getInt("completion_percent"),
                        startDate = obj.getString("start_date"),
                        expectedEnd = obj.getString("expected_end"),
                        description = obj.getString("description"),
                        beforeImage = obj.getString("before_image"),
                        afterImage = obj.getString("after_image")
                    )
                )
            }
            // Save parsed data into Room DB
            projectDao.insertProjects(projectsList)
        }
    }

    fun getProjectDetails(projectId: String): Flow<ProjectEntity> {
        return projectDao.getProjectById(projectId)
    }

    suspend fun submitIssue(report: IssueReport) {
        projectDao.insertIssueReport(report)
    }
}