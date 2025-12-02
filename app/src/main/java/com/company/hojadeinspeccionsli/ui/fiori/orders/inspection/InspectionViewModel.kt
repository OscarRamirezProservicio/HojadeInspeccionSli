package com.company.hojadeinspeccionsli.ui.fiori.orders.inspection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.company.hojadeinspeccionsli.domain.inspection.usecase.GetInspectionStepInfoUseCase
import com.company.hojadeinspeccionsli.domain.inspection.usecase.GetInspectionTotalStepsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class InspectionViewModel(
    private val getStepInfo: GetInspectionStepInfoUseCase,
    private val getTotalSteps: GetInspectionTotalStepsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(InspectionUiState(isLoading = true))
    val uiState: StateFlow<InspectionUiState> = _uiState

    private var timerJob: Job? = null
    private var isTotalLoaded = false

    // --- NUEVO: guardar el número de orden (desde Detail/Nav)
    fun setOrderNumber(number: String) {
        if (number.isNotBlank() && _uiState.value.orderNumber.isBlank()) {
            _uiState.value = _uiState.value.copy(orderNumber = number)
        }
    }

    fun onStepChanged(newStep: Int) {
        viewModelScope.launch {
            if (!isTotalLoaded) {
                val total = getTotalSteps()
                _uiState.value = _uiState.value.copy(totalSteps = total)
                isTotalLoaded = true
            }
            val prev = _uiState.value.step
            val transitionToProduction = (prev <= 2 && newStep >= 3)

            // Si entramos por primera vez al 3 desde 2, reiniciamos intentos y campos
            val resetStep3 = (newStep == 3 && prev < 3)
            val resetStep4 = (newStep == 4 && prev < 4)
            val resetStep5 = (newStep == 5 && prev < 5)
            val resetStep6 = (newStep == 6 && prev < 6)
            val resetStep7 = (newStep == 7 && prev < 7)
            val resetStatusStep = (newStep == 8 && _uiState.value.step < 8)

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                step = newStep,
                showErrors = false,
                step3Try = if (resetStep3) 1 else _uiState.value.step3Try,
                step3BorderOp = if (resetStep3) "" else _uiState.value.step3BorderOp,
                step3Center = if (resetStep3) "" else _uiState.value.step3Center,
                step3BorderMotriz = if (resetStep3) "" else _uiState.value.step3BorderMotriz,
                // Step 4 reset (mediciones vacías; Burr auto)
                step4Measurements = if (resetStep4) emptyList() else _uiState.value.step4Measurements,
                step4BurrPercent = if (resetStep4) autoBurr() else _uiState.value.step4BurrPercent,
                // Step 5 reset
                step5Measurements = if (resetStep5) emptyList() else _uiState.value.step5Measurements,
                step5ItsOk = if (resetStep5) false else _uiState.value.step5ItsOk,
                step5HasOutOfRange = if (resetStep5) false else _uiState.value.step5HasOutOfRange,
                // Step 6 reset
                step6Issues = if (resetStep6) List(9) { false } else _uiState.value.step6Issues,
                step6Comment = if (resetStep6) "" else _uiState.value.step6Comment,
                // STEP 7 reset
                step7MaterialTapes = if (resetStep7) "" else _uiState.value.step7MaterialTapes,
                step7MaterialKg = if (resetStep7) "" else _uiState.value.step7MaterialKg,
                step7RolloTapes = if (resetStep7) "" else _uiState.value.step7RolloTapes,
                step7RolloKg = if (resetStep7) "" else _uiState.value.step7RolloKg,
                step7PyCTapes = if (resetStep7) "" else _uiState.value.step7PyCTapes,
                step7PyCKg = if (resetStep7) "" else _uiState.value.step7PyCKg,
                step7MaterialPhotoSaved = if (resetStep7) false else _uiState.value.step7MaterialPhotoSaved,
                step7RolloPhotoSaved = if (resetStep7) false else _uiState.value.step7RolloPhotoSaved,
                // STEP 8 Status
                stepStatusAccepted = if (resetStatusStep) true else _uiState.value.stepStatusAccepted,
                stepStatusComments = if (resetStatusStep) "" else _uiState.value.stepStatusComments
            )

            val info = getStepInfo(newStep)

            // --- NUEVO: si estamos en Step 1, extrae "Initial Weight" y guarda en kg
            val newInitial = if (newStep == 1) {
                info.fields.firstOrNull { it.first.contains("Initial Weight", ignoreCase = true) }
                    ?.second
                    ?.let { extractDouble(it) }
            } else null

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                stepInfo = info,
                step1InitialWeightKg = newInitial ?: _uiState.value.step1InitialWeightKg
            )

            if (transitionToProduction) {
                _uiState.value = _uiState.value.copy(productionElapsedMillis = 0L)
            }
            startTimer()
        }
    }

    fun startTimer() {
        if (timerJob != null) return
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val s = _uiState.value.step
                _uiState.value = if (s <= 2) {
                    _uiState.value.copy(
                        setupElapsedMillis = _uiState.value.setupElapsedMillis + 1000,
                        isRunning = true
                    )
                } else {
                    _uiState.value.copy(
                        productionElapsedMillis = _uiState.value.productionElapsedMillis + 1000,
                        isRunning = true
                    )
                }
            }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
        _uiState.value = _uiState.value.copy(isRunning = false)
    }

    fun resetActiveTimer() {
        _uiState.value = if (_uiState.value.step <= 2) {
            _uiState.value.copy(setupElapsedMillis = 0L)
        } else {
            _uiState.value.copy(productionElapsedMillis = 0L)
        }
    }

    /** Placeholder para cálculo automático del Burr. Reemplaza con tu fórmula/fuente real. */
    private fun autoBurr(): String = "0.6 %"

    // ----- STEP 2 -----
    fun onInsideDiameterSelected(value: String) {
        _uiState.value = _uiState.value.copy(step2InsideDiameter = value)
    }
    fun onClearHorizontalChanged(value: String) {
        _uiState.value = _uiState.value.copy(step2ClearHorizontal = value)
    }

    // ----- STEP 3 (Thickness) -----
    fun onStep3BorderOpChanged(value: String) {
        _uiState.value = _uiState.value.copy(step3BorderOp = value)
    }
    fun onStep3CenterChanged(value: String) {
        _uiState.value = _uiState.value.copy(step3Center = value)
    }
    fun onStep3BorderMotrizChanged(value: String) {
        _uiState.value = _uiState.value.copy(step3BorderMotriz = value)
    }
    /** Se invoca cuando el usuario presiona "Reintentar". */
    fun onStep3Retry() {
        val s = _uiState.value
        if (s.step3Try < 3) {
            _uiState.value = s.copy(step3Try = s.step3Try + 1)
        }
    }

    // ------- STEP 4 -------
    /** Configura el total requerido cuando ya tengas el dato real. */
    fun setStep4RequiredCount(count: Int) {
        _uiState.value = _uiState.value.copy(step4RequiredCount = count)
    }

    fun addStep4Measurement() {
        val s = _uiState.value
        if (s.step4Measurements.size < s.step4RequiredCount) {
            _uiState.value = s.copy(step4Measurements = s.step4Measurements + "")
        }
    }

    fun updateStep4Measurement(index: Int, value: String) {
        val s = _uiState.value
        if (index in s.step4Measurements.indices) {
            val newList = s.step4Measurements.toMutableList()
            newList[index] = value
            _uiState.value = s.copy(step4Measurements = newList)
        }
    }

    // ------- STEP 5 -------
    fun setStep5RequiredCount(count: Int) {
        _uiState.value = _uiState.value.copy(step5RequiredCount = count)
    }

    fun addStep5Measurement() {
        val s = _uiState.value
        if (s.step5Measurements.size < s.step5RequiredCount) {
            _uiState.value = s.copy(step5Measurements = s.step5Measurements + "")
        }
    }

    fun updateStep5Measurement(index: Int, value: String) {
        val s = _uiState.value
        if (index in s.step5Measurements.indices) {
            val list = s.step5Measurements.toMutableList()
            list[index] = value
            val out = list.any { v ->
                v.toDoubleOrNull()?.let { it !in s.step5RangeMin..s.step5RangeMax } ?: true
            }
            _uiState.value = s.copy(step5Measurements = list, step5HasOutOfRange = out)
        }
    }

    // ------- STEP 6 -------
    fun toggleStep6Issue(index: Int, checked: Boolean) {
        val s = _uiState.value
        if (index in s.step6Issues.indices) {
            val list = s.step6Issues.toMutableList()
            list[index] = checked
            _uiState.value = s.copy(step6Issues = list)
        }
    }

    fun setStep6Comment(text: String) {
        _uiState.value = _uiState.value.copy(step6Comment = text)
    }

    fun setStep5ItsOk(checked: Boolean) {
        _uiState.value = _uiState.value.copy(step5ItsOk = checked)
    }
    fun setShowErrors(show: Boolean) {
        _uiState.value = _uiState.value.copy(showErrors = show)
    }

    // ------- STEP 7 handlers -------
    fun setStep7MaterialTapes(v: String) { _uiState.value = _uiState.value.copy(step7MaterialTapes = v) }
    fun setStep7MaterialKg(v: String)     { _uiState.value = _uiState.value.copy(step7MaterialKg = v) }
    fun setStep7RolloTapes(v: String)     { _uiState.value = _uiState.value.copy(step7RolloTapes = v) }
    fun setStep7RolloKg(v: String)        { _uiState.value = _uiState.value.copy(step7RolloKg = v) }
    fun setStep7PyCTapes(v: String)       { _uiState.value = _uiState.value.copy(step7PyCTapes = v) }
    fun setStep7PyCKg(v: String)          { _uiState.value = _uiState.value.copy(step7PyCKg = v) }

    fun markStep7MaterialPhotoSaved() {
        _uiState.value = _uiState.value.copy(step7MaterialPhotoSaved = true)
    }

    fun markStep7RolloPhotoSaved() {
        _uiState.value = _uiState.value.copy(step7RolloPhotoSaved = true)
    }

    // --- NUEVO: util para parsear "13,310.00 kg" -> 13310.00
    private fun extractDouble(raw: String): Double? {
        val cleaned = raw.replace(",", "").trim()
        val number = cleaned.takeWhile { it.isDigit() || it == '.' || it == '-' }
        return number.toDoubleOrNull()
    }

    // --- STEP 8
    fun setStatusAccepted(accepted: Boolean) {
        _uiState.value = _uiState.value.copy(stepStatusAccepted = accepted)
    }
    fun setStatusComments(text: String) {
        _uiState.value = _uiState.value.copy(stepStatusComments = text)
    }

    // --- STEP 9 (setters)
    fun setStep9PyC(v: String) = run { _uiState.value = _uiState.value.copy(step9PyC = v) }
    fun setStep9Comments(v: String) = run { _uiState.value = _uiState.value.copy(step9Comments = v) }
}

@Suppress("UNCHECKED_CAST")
class InspectionViewModelFactory(
    private val getStepInfo: GetInspectionStepInfoUseCase,
    private val getTotalSteps: GetInspectionTotalStepsUseCase
) : ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return InspectionViewModel(getStepInfo, getTotalSteps) as T
    }
}