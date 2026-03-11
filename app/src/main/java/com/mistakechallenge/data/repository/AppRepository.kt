package com.mistakechallenge.data.repository

import android.content.Context
import com.mistakechallenge.data.db.AppDatabase
import com.mistakechallenge.data.db.entity.Mistake
import com.mistakechallenge.data.db.entity.Project
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val projectDao = db.projectDao()
    private val mistakeDao = db.mistakeDao()

    // Projects
    fun getAllProjects() = projectDao.getAllProjects()

    suspend fun getProjectById(id: Long) = projectDao.getProjectById(id)

    suspend fun insertProject(project: Project): Long = withContext(Dispatchers.IO) {
        projectDao.insertProject(project)
    }

    suspend fun updateProject(project: Project) = withContext(Dispatchers.IO) {
        projectDao.updateProject(project)
    }

    suspend fun deleteProject(project: Project) = withContext(Dispatchers.IO) {
        projectDao.deleteProject(project)
    }

    // Mistakes
    fun getMistakesByProject(projectId: Long) = mistakeDao.getMistakesByProject(projectId)

    fun getMistakesByProjectAndDate(projectId: Long, date: String) =
        mistakeDao.getMistakesByProjectAndDate(projectId, date)

    fun countMistakesForProjectTodayLive(projectId: Long, date: String) =
        mistakeDao.countMistakesForProjectTodayLive(projectId, date)

    suspend fun countMistakesForProjectToday(projectId: Long, date: String): Int =
        withContext(Dispatchers.IO) {
            mistakeDao.countMistakesForProjectToday(projectId, date)
        }

    suspend fun insertMistake(mistake: Mistake): Long = withContext(Dispatchers.IO) {
        mistakeDao.insertMistake(mistake)
    }

    suspend fun deleteMistake(mistake: Mistake) = withContext(Dispatchers.IO) {
        mistakeDao.deleteMistake(mistake)
    }
}
