package com.company.hojadeinspeccionsli.domain.inspection.model

/** Información mostrada en un paso del proceso de inspección. */
data class InspectionStepInfo(
    val step: Int,
    val title: String,
    /** Pares Clave-Valor para el cuerpo central. */
    val fields: List<Pair<String, String>>
)
