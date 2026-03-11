package com.mistakechallenge.data.db.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.mistakechallenge.data.db.entity.Mistake

@Dao
interface MistakeDao {

    @Query("SELECT * FROM mistakes WHERE projectId = :projectId ORDER BY timestamp DESC")
    fun getMistakesByProject(projectId: Long): LiveData<List<Mistake>>

    @Query("SELECT * FROM mistakes WHERE projectId = :projectId AND dateAdded = :date ORDER BY timestamp DESC")
    fun getMistakesByProjectAndDate(projectId: Long, date: String): LiveData<List<Mistake>>

    @Query("SELECT COUNT(*) FROM mistakes WHERE projectId = :projectId AND dateAdded = :date")
    suspend fun countMistakesForProjectToday(projectId: Long, date: String): Int

    @Query("SELECT COUNT(*) FROM mistakes WHERE projectId = :projectId AND dateAdded = :date")
    fun countMistakesForProjectTodayLive(projectId: Long, date: String): LiveData<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: Mistake): Long

    @Delete
    suspend fun deleteMistake(mistake: Mistake)

    @Query("DELETE FROM mistakes WHERE id = :mistakeId")
    suspend fun deleteMistakeById(mistakeId: Long)

    @Query("SELECT * FROM mistakes WHERE projectId = :projectId AND dateAdded = :date")
    suspend fun getMistakesForProjectToday(projectId: Long, date: String): List<Mistake>
}
