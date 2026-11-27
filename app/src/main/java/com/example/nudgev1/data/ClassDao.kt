package com.example.nudgev1.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassDao {
    @Query("SELECT * FROM classes ORDER BY startMinutes ASC")
    fun getAllClasses(): Flow<List<ClassSchedule>>

    @Query("SELECT * FROM classes")
    suspend fun getAllClassesOnce(): List<ClassSchedule>

    @Insert
    suspend fun insertClass(classSchedule: ClassSchedule)

    @Update
    suspend fun updateClass(classSchedule: ClassSchedule)

    @Delete
    suspend fun deleteClass(classSchedule: ClassSchedule)

    @Query("DELETE FROM classes")
    suspend fun deleteAllClasses()
}
