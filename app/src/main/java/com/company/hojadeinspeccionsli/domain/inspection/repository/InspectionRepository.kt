package com.company.hojadeinspeccionsli.domain.inspection.repository

import com.company.hojadeinspeccionsli.domain.inspection.model.InspectionStepInfo

interface InspectionRepository {
    suspend fun getTotalSteps(): Int
    suspend fun getStepInfo(step: Int): InspectionStepInfo
}
