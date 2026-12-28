package com.acenxn.apti.domain.repository

import com.acenxn.apti.domain.model.*
import kotlinx.coroutines.flow.Flow

fun interface ContentRepository {
    suspend fun load(): ContentBank
}

interface ProgressRepository {
    val dashboard: Flow<DashboardProgress>
    suspend fun save(result: SessionResult)
    suspend fun advance(trick: Trick, steps: Int)
}
