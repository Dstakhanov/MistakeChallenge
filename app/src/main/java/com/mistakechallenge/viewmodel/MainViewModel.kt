package com.mistakechallenge.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.mistakechallenge.data.db.entity.Project
import com.mistakechallenge.data.repository.AppRepository
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ProjectWithProgress(
    val project: Project,
    val todayMistakes: Int,
    val isCompleted: Boolean
)

data class OverallProgress(
    val current: Int,
    val total: Int
) {
    val isComplete: Boolean get() = total > 0 && current >= total
    val percentage: Int get() = if (total == 0) 0 else ((current.toFloat() / total) * 100).toInt()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)
    val today: String = LocalDate.now().toString()

    val allProjects: LiveData<List<Project>> = repository.getAllProjects()

    private val _projectsWithProgress = MediatorLiveData<List<ProjectWithProgress>>()
    val projectsWithProgress: LiveData<List<ProjectWithProgress>> = _projectsWithProgress

    private val _overallProgress = MutableLiveData<OverallProgress>()
    val overallProgress: LiveData<OverallProgress> = _overallProgress

    // Tracks per-project mistake counts observed via live data
    private val mistakeCountSources = mutableMapOf<Long, LiveData<Int>>()

    // Cached counts
    private val mistakeCounts = mutableMapOf<Long, Int>()

    init {
        _projectsWithProgress.addSource(allProjects) { projects ->
            refreshMistakeSources(projects)
        }
    }

    private fun refreshMistakeSources(projects: List<Project>) {
        // Remove old sources
        mistakeCountSources.values.forEach { liveData ->
            _projectsWithProgress.removeSource(liveData)
        }
        mistakeCountSources.clear()

        if (projects.isEmpty()) {
            _projectsWithProgress.value = emptyList()
            _overallProgress.value = OverallProgress(0, 0)
            return
        }

        // Add new sources
        projects.forEach { project ->
            val countLive = repository.countMistakesForProjectTodayLive(project.id, today)
            mistakeCountSources[project.id] = countLive
            _projectsWithProgress.addSource(countLive) { count ->
                mistakeCounts[project.id] = count ?: 0
                updateProjectsWithProgress(projects)
            }
        }

        // Trigger initial update
        updateProjectsWithProgress(projects)
    }

    private fun updateProjectsWithProgress(projects: List<Project>) {
        val list = projects.map { project ->
            val count = mistakeCounts[project.id] ?: 0
            ProjectWithProgress(
                project = project,
                todayMistakes = count,
                isCompleted = project.dailyGoal > 0 && count >= project.dailyGoal
            )
        }
        _projectsWithProgress.value = list

        val totalGoal = projects.sumOf { it.dailyGoal }
        val totalDone = projects.sumOf { p ->
            val count = mistakeCounts[p.id] ?: 0
            minOf(count, p.dailyGoal)
        }
        _overallProgress.value = OverallProgress(totalDone, totalGoal)
    }

    fun insertProject(name: String, description: String, dailyGoal: Int) {
        viewModelScope.launch {
            repository.insertProject(
                Project(name = name, description = description, dailyGoal = dailyGoal)
            )
        }
    }

    fun updateProject(project: Project) {
        viewModelScope.launch {
            repository.updateProject(project)
        }
    }

    fun deleteProject(project: Project) {
        viewModelScope.launch {
            repository.deleteProject(project)
        }
    }
}
