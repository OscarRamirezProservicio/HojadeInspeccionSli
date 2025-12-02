package com.company.hojadeinspeccionsli.domain.inspection.usecase

import com.company.hojadeinspeccionsli.domain.inspection.model.InspectionStepInfo
import com.company.hojadeinspeccionsli.domain.inspection.repository.InspectionRepository

class GetInspectionStepInfoUseCase(private val repo: InspectionRepository) {
    suspend operator fun invoke(step: Int): InspectionStepInfo = repo.getStepInfo(step)
}
