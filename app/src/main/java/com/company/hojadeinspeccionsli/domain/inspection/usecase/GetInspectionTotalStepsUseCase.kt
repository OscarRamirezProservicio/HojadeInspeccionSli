package com.company.hojadeinspeccionsli.domain.inspection.usecase

import com.company.hojadeinspeccionsli.domain.inspection.repository.InspectionRepository

class GetInspectionTotalStepsUseCase(private val repo: InspectionRepository) {
    suspend operator fun invoke(): Int = repo.getTotalSteps()
}
