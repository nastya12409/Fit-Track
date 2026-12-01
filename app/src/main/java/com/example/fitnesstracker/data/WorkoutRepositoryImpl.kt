package com.example.fitnesstracker.data

import com.example.fitnesstracker.data.local.WorkoutDao
import com.example.fitnesstracker.data.local.WorkoutEntry
import com.example.fitnesstracker.domain.WorkoutRepository
import kotlinx.coroutines.flow.Flow


class WorkoutRepositoryImpl(
    private val dao: WorkoutDao
) : WorkoutRepository {

    override fun observeAll(): Flow<List<WorkoutEntry>> = dao.getAll()

    override suspend fun add(entry: WorkoutEntry) = dao.insert(entry)

    override suspend fun delete(id: Int) = dao.delete(id)
}