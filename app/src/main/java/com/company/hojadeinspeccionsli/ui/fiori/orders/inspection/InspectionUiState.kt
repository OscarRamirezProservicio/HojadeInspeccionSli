package com.company.hojadeinspeccionsli.ui.fiori.orders.inspection

import com.company.hojadeinspeccionsli.domain.inspection.model.InspectionStepInfo

data class InspectionUiState(
    val isLoading: Boolean = true,
    val step: Int = 1,
    val totalSteps: Int = 11,
    val stepInfo: InspectionStepInfo? = null,

    // Timers por fase
    val setupElapsedMillis: Long = 0L,        // pasos 1..2
    val productionElapsedMillis: Long = 0L,   // pasos >=3
    val isRunning: Boolean = true,

    // --- Validación UI ---
    val showErrors: Boolean = false,

    // --- Campos específicos del Step 2 ---
    val step2UseType: String = "EX",          // fijo y no editable
    val step2InsideDiameter: String = "",     // "20pg" o "24pg"
    val step2ClearHorizontal: String = "",     // texto libre

    // ----- STEP 3 (Thickness) -----
    val step3Try: Int = 1,                    // contador de intentos (1..3)
    val step3BorderOp: String = "",
    val step3Center: String = "",
    val step3BorderMotriz: String = "",
    val step3RangeMin: Double = 0.0291,       // valores fijos por ahora
    val step3RangeMax: Double = 0.0337,
    val step3Unit: String = "PG",

    // ----- STEP 4 (Thickness validation por producto) -----
    /** Cantidad total de productos a medir (placeholder: 3). */
    val step4RequiredCount: Int = 3,
    /** Lista de mediciones ingresadas (tamaño <= requiredCount). */
    val step4Measurements: List<String> = emptyList(),
    /** Rango de aceptación (puede venir de backend; por ahora igual al de step 3). */
    val step4RangeMin: Double = 0.0291,
    val step4RangeMax: Double = 0.0337,
    val step4Unit: String = "PG",
    /** % Burr (start) automático (solo lectura). */
    val step4BurrPercent: String = "0.0 %",

    // ----- STEP 5 (Weight por producto) -----
    val step5RequiredCount: Int = 3,            // cámbialo cuando tengas el real
    val step5Measurements: List<String> = emptyList(),
    val step5RangeMin: Double = 100.0,          // ejemplo; ajusta a tu rango real
    val step5RangeMax: Double = 120.0,
    val step5Unit: String = "kg",
    val step5ItsOk: Boolean = false,            // checkbox "It's OK?"
    val step5HasOutOfRange: Boolean = false,     // si alguna medición quedó fuera de rango

    // ----- STEP 6 (Surface – issues + comments) -----
    val step6Issues: List<Boolean> = List(9) { false },  // 9 switches (todos en false al inicio)
    val step6Comment: String = "",

    // ----- STEP 7 (Non-compliant Product) -----
    val step7MaterialTapes: String = "",
    val step7MaterialKg: String = "",
    val step7RolloTapes: String = "",
    val step7RolloKg: String = "",
    val step7PyCTapes: String = "",
    val step7PyCKg: String = "",
    // flags simples para mostrar estados de foto tomada
    val step7MaterialPhotoSaved: Boolean = false,
    val step7RolloPhotoSaved: Boolean = false,

    // --- Identidad de la orden (llega desde Detail / repositorio)
    val orderNumber: String = "",

    // --- Dato calculado desde Step 1 (Initial Weight)
    val step1InitialWeightKg: Double? = null,

    // --- STEP 8
    // ----- STATUS STEP (Accepted / Rejected) -----
    val stepStatusAccepted: Boolean = true,  // default: Accepted
    val stepStatusComments: String = "",

    // --- STEP 9 (Result)
    val step9PyC: String = "",
    val step9Comments: String = ""
)