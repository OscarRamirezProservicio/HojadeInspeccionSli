package com.company.hojadeinspeccionsli.data.inspection

import com.company.hojadeinspeccionsli.domain.inspection.model.InspectionStepInfo
import com.company.hojadeinspeccionsli.domain.inspection.repository.InspectionRepository
import kotlinx.coroutines.delay

class InspectionRepository :
    InspectionRepository {

    private val total = 11

    override suspend fun getTotalSteps(): Int {
        delay(80)
        return total
    }

    override suspend fun getStepInfo(step: Int): InspectionStepInfo {
        delay(120)
        return when (step) {
            1 -> InspectionStepInfo(
                step = 1,
                title = "1. Roll Data",
                fields = listOf(
                    "Batch" to "2244992",
                    "Description" to "ROLL RFRI.0787”(01.99MM)X50.907”(1293.04M) 60X",
                    "Supplier" to "TERNIUM MEXICO SA DE CV",
                    "Thickness" to "0.0760 - 0.0815 in",
                    "Width" to "0 mm",
                    "Initial Weight" to "13,310.00 kg",
                    "Final Weight" to "0 kg",
                    "Additional Process Features" to "CPTC093523995D0S8 (ID:1537284): 0 (OBS: NUMERO DE PARTES: 1 PARTE)"
                )
            )
            2 -> InspectionStepInfo(
                step = 2,
                title = "2. Set-Up",
                // En step 2 los campos son interactivos, por eso no devolvemos pares aquí
                fields = listOf(
                    "Use" to "EX"
                )
            )
            7 -> InspectionStepInfo(
                step = 7,
                title = "8. Non-compliant Product",
                fields = emptyList()
            )
            else -> InspectionStepInfo(
                step = step,
                title = "$step. Step placeholder",
                fields = listOf(
                    "Info A" to "Value A (static)",
                    "Info B" to "Value B (static)",
                    "Info C" to "Value C (static)"
                )
            )
        }
    }
}