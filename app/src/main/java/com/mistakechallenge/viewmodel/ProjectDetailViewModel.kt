package com.mistakechallenge.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.mistakechallenge.data.db.entity.Mistake
import com.mistakechallenge.data.db.entity.Project
import com.mistakechallenge.data.repository.AppRepository
import kotlinx.coroutines.launch
import java.time.LocalDate

class ProjectDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)
    val today: String = LocalDate.now().toString()

    private val _projectId = MutableLiveData<Long>()

    val project: LiveData<Project?> = _projectId.switchMap { id ->
        liveData { emit(repository.getProjectById(id)) }
    }

    val todayMistakes: LiveData<List<Mistake>> = _projectId.switchMap { id ->
        repository.getMistakesByProjectAndDate(id, today)
    }

    val allMistakes: LiveData<List<Mistake>> = _projectId.switchMap { id ->
        repository.getMistakesByProject(id)
    }

    val todayMistakeCount: LiveData<Int> = _projectId.switchMap { id ->
        repository.countMistakesForProjectTodayLive(id, today)
    }

    private val _justReachedGoal = MutableLiveData<Boolean>(false)
    val justReachedGoal: LiveData<Boolean> = _justReachedGoal

    private var previousCount = 0
    private var goalAlreadyCelebrated = false

    fun setProjectId(projectId: Long) {
        _projectId.value = projectId
    }

    fun addMistake(description: String) {
        val projectId = _projectId.value ?: return
        viewModelScope.launch {
            repository.insertMistake(
                Mistake(
                    projectId = projectId,
                    description = description,
                    dateAdded = today
                )
            )
            // Check if goal reached
            val proj = repository.getProjectById(projectId)
            if (proj != null && proj.dailyGoal > 0) {
                val count = repository.countMistakesForProjectToday(projectId, today)
                if (count >= proj.dailyGoal && !goalAlreadyCelebrated) {
                    goalAlreadyCelebrated = true
                    _justReachedGoal.postValue(true)
                }
            }
        }
    }

    fun resetGoalCelebrated() {
        _justReachedGoal.value = false
    }

    fun deleteMistake(mistake: Mistake) {
        viewModelScope.launch {
            repository.deleteMistake(mistake)
            goalAlreadyCelebrated = false
        }
    }

    fun updateProject(name: String, description: String, dailyGoal: Int) {
        val projectId = _projectId.value ?: return
        viewModelScope.launch {
            val existing = repository.getProjectById(projectId) ?: return@launch
            repository.updateProject(
                existing.copy(name = name, description = description, dailyGoal = dailyGoal)
            )
        }
    }
}
