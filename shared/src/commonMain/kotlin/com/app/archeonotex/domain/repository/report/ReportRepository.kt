package com.app.archeonotex.domain.repository.report

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.Report
import kotlinx.coroutines.flow.Flow


interface ReportRepository {
    fun getReportsForProject(projectId: String): Flow<List<Report>>

    fun getReportById(id: String): Flow<Report?>

    suspend fun generateReport(projectId: String): Result<Report, DataError.Local>

    suspend fun deleteReport(id: String): EmptyResult<DataError.Local>

    suspend fun deleteReportsForProject(projectId: String): EmptyResult<DataError.Local>
}