package com.company.hojadeinspeccionsli.ui.fiori.orders.inspection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.outlined.CameraAlt
import com.company.hojadeinspeccionsli.service.SAPServiceManager
import com.sap.cloud.android.odata.container.Container
import com.sap.cloud.android.odata.container.ContainerManager
import com.sap.cloud.mobile.fiori.compose.keyvaluecell.model.FioriKeyValueCellContent
import com.sap.cloud.mobile.fiori.compose.keyvaluecell.ui.FioriKeyValueCell

// Step Progress Indicator (Fiori)
import com.sap.cloud.mobile.fiori.compose.stepprogress.*
import com.sap.cloud.mobile.fiori.compose.stepprogress.StepProgressNode.StepStates
import com.sap.cloud.mobile.fiori.compose.stepprogress.StepProgressNode.NodeDirection

// ListPicker (para Inside Diameter)
import com.sap.cloud.mobile.fiori.compose.listpicker.ui.ListPicker
import com.sap.cloud.mobile.fiori.compose.listpicker.model.ListPickerData
import com.sap.cloud.mobile.fiori.compose.listpicker.model.FooterData
import com.sap.cloud.mobile.kotlin.odata.core.SchemaFormat.Companion.formatDecimal
import kotlinx.coroutines.withContext
import kotlin.contracts.Effect


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InspectionStepScreen(
    state: InspectionUiState,
    onBack: () -> Unit,
    onSelectStep: (Int) -> Unit,
    onContinue: () -> Unit,
    onStopTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onStartTimer: () -> Unit,
    // STEP 2
    onInsideDiameterSelected: (String) -> Unit,
    onClearHorizontalChanged: (String) -> Unit,
    // STEP 3
    onStep3BorderOpChanged: (String) -> Unit,
    onStep3CenterChanged: (String) -> Unit,
    onStep3BorderMotrizChanged: (String) -> Unit,
    onStep3Retry: () -> Unit,
    // Step 4
    onAddStep4: () -> Unit,
    onUpdateStep4: (index: Int, value: String) -> Unit,
    onSetShowErrors: (Boolean) -> Unit,
    // Step 5
    onAddStep5: () -> Unit,
    onUpdateStep5: (index: Int, value: String) -> Unit,
    onToggleStep5ItsOk: (Boolean) -> Unit,
    // Step 6
    onToggleStep6Issue: (index: Int, checked: Boolean) -> Unit,
    onChangeStep6Comment: (String) -> Unit,
    // Step 7
    onStep7MaterialTapes: (String) -> Unit,
    onStep7MaterialKg: (String) -> Unit,
    onStep7RolloTapes: (String) -> Unit,
    onStep7RolloKg: (String) -> Unit,
    onStep7PyCTapes: (String) -> Unit,
    onStep7PyCKg: (String) -> Unit,
    onStep7TakePhotoMaterial: () -> Unit,
    onStep7TakePhotoRollo: () -> Unit,
    // STEP 8
    onToggleStatusAccepted: (Boolean) -> Unit,
    onChangeStatusComments: (String) -> Unit,
    // STEP 9
    onSetStep9PyC: (String) -> Unit,
    onSetStep9Comments: (String) -> Unit,
) {
    var currentUser by remember { mutableStateOf("loading...") }
    var hojainsp by remember { mutableStateOf("loading...") }

    var showAllSteps by remember { mutableStateOf(false) }

    // Construcción del Step Progress Indicator
    val stepList = remember(state.step, state.totalSteps) {
        StepList().apply {
            (1..state.totalSteps).forEach { i ->
                val st = when {
                    i == 5 && state.step5HasOutOfRange -> StepStates.ERROR
                    i < state.step -> StepStates.COMPLETE
                    i == state.step -> StepStates.ACTIVE
                    else -> StepStates.DEFAULT
                }

                addNodeData(StepsNodeData(stepName = i.toString(), stepStates = st))
            }
            currentDataItem = state.step - 1
            updateList()
        }
    }

    LaunchedEffect(Unit) {
        val hi = SAPServiceManager.container?.getHojasInspeccionTypeWithKey("102345")

        currentUser = hi?.currentUser ?: ""
        hojainsp = hi?.idInspeccion ?: ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Processing Inspection Sheet") },
                navigationIcon = {
                    IconButton(onClick = { onStopTimer(); onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            // Footer fijo: Stop (izq) | Tiempo (centro) | Reset (der)
            BottomAppBar {
                TextButton(
                    onClick = { if (state.isRunning) onStopTimer() else onStartTimer() },
                    modifier = Modifier.weight(1f)
                ) { Text(if (state.isRunning) "Stop" else "Start") }

                val elapsed =
                    if (state.step <= 2) state.setupElapsedMillis else state.productionElapsedMillis
                Text(
                    text = formatHms(elapsed),
                    modifier = Modifier.weight(1f),
                    fontSize = 16.sp
                )

                TextButton(
                    onClick = onResetTimer,
                    modifier = Modifier.weight(1f)
                ) { Text("Reset") }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            Text(
                text = "hojains: $hojainsp - currentuser: $currentUser"
            )

            // ---- Step Progress Indicator con botón "All Steps" ----
            StepperProgress(
                stepList = stepList,
                direction = NodeDirection.HORIZONTAL,
                leftHeaderText = state.stepInfo?.title ?: "Step ${state.step}",
                rightButtonText = "All Steps (${state.totalSteps})",
                onRightButtonClick = { showAllSteps = true },
                onNodeClick = { index ->
                    val target = index + 1
                    if (target != state.step) onSelectStep(target)
                }
            )

            Spacer(Modifier.height(12.dp))

            if (state.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else {
                when (state.step) {
                    2 -> {
                        val continueEnabled = state.step2InsideDiameter.isNotBlank() &&
                                state.step2ClearHorizontal.isNotBlank()

                        Step2Content(
                            useType = state.step2UseType,                       // "EX"
                            insideDiameter = state.step2InsideDiameter,         // "20pg" / "24pg"
                            clearHorizontal = state.step2ClearHorizontal,       // texto libre
                            continueEnabled = continueEnabled,
                            onInsideDiameterSelected = onInsideDiameterSelected,
                            onClearHorizontalChanged = onClearHorizontalChanged,
                            onContinue = onContinue
                        )
                    }
                    3 -> Step3ThicknessContent(
                        tryCount = state.step3Try,
                        rangeMin = state.step3RangeMin,
                        rangeMax = state.step3RangeMax,
                        unit = state.step3Unit,
                        borderOp = state.step3BorderOp,
                        center = state.step3Center,
                        borderMotriz = state.step3BorderMotriz,
                        onBorderOpChanged = onStep3BorderOpChanged,
                        onCenterChanged = onStep3CenterChanged,
                        onBorderMotrizChanged = onStep3BorderMotrizChanged,
                        onRetry = onStep3Retry,
                        onContinue = onContinue
                    )
                    4 -> Step4ThicknessValidationContent(
                        required = state.step4RequiredCount,
                        measurements = state.step4Measurements,
                        rangeMin = state.step4RangeMin,
                        rangeMax = state.step4RangeMax,
                        unit = state.step4Unit,
                        burrPercent = state.step4BurrPercent,
                        showErrors = state.showErrors,
                        onAdd = onAddStep4,
                        onChangeAt = onUpdateStep4,
                        onTryContinue = {
                            val allFilled = state.step4Measurements.size == state.step4RequiredCount &&
                                    state.step4Measurements.all { it.isNotBlank() }
                            val allValid = allFilled && state.step4Measurements.all { v ->
                                v.toDoubleOrNull()?.let { it in state.step4RangeMin..state.step4RangeMax } ?: false
                            }
                            if (allValid) onContinue() else onSetShowErrors(true)
                        }
                    )
                    5 -> Step5WeightContent(
                        required = state.step5RequiredCount,
                        measurements = state.step5Measurements,
                        rangeMin = state.step5RangeMin,
                        rangeMax = state.step5RangeMax,
                        unit = state.step5Unit,
                        itsOk = state.step5ItsOk,
                        onToggleItsOk = onToggleStep5ItsOk,
                        onAdd = onAddStep5,
                        onChangeAt = onUpdateStep5,
                        onTryContinue = {
                            // Para continuar: todas las mediciones capturadas (no vacías).
                            val allFilled = state.step5Measurements.size == state.step5RequiredCount &&
                                    state.step5Measurements.all { it.isNotBlank() }
                            // Aunque haya fuera de rango, se permite continuar (coordinador valida después)
                            if (allFilled) onContinue()
                        }
                    )
                    6 -> Step6SurfaceContent(
                        issues = state.step6Issues,
                        comment = state.step6Comment,
                        onToggleIssue = onToggleStep6Issue,
                        onCommentChange = onChangeStep6Comment,
                        // Continue habilitado solo si: (no hay issues activos) OR (hay activo(s) y comentario no vacío)
                        onTryContinue = {
                            val anyActive = state.step6Issues.any { it }
                            val canContinue = !anyActive || state.step6Comment.isNotBlank()
                            if (canContinue) onContinue()
                        }
                    )
                    7 -> Step7NonCompliantContent(
                        materialTapes = state.step7MaterialTapes,
                        materialKg = state.step7MaterialKg,
                        rolloTapes = state.step7RolloTapes,
                        rolloKg = state.step7RolloKg,
                        pycTapes = state.step7PyCTapes,
                        pycKg = state.step7PyCKg,
                        onMaterialTapes = onStep7MaterialTapes,
                        onMaterialKg = onStep7MaterialKg,
                        onRolloTapes = onStep7RolloTapes,
                        onRolloKg = onStep7RolloKg,
                        onPyCTapes = onStep7PyCTapes,
                        onPyCKg = onStep7PyCKg,
                        onTakePhotoMaterial = onStep7TakePhotoMaterial,
                        onTakePhotoRollo = onStep7TakePhotoRollo,
                        onContinue = onContinue
                    )
                    8 -> Step8StatusContent(
                        accepted = state.stepStatusAccepted,
                        comments = state.stepStatusComments,
                        onToggleAccepted = onToggleStatusAccepted,
                        onCommentsChange = onChangeStatusComments,
                        onContinue = onContinue
                    )
                    9 -> Step9ResultContent(
                        orderNumber = state.orderNumber,
                        tapesCount = state.step4RequiredCount, // o state.step4Measurements.size
                        kilograms = state.step1InitialWeightKg ?: 0.0,
                        totalWeightPT = state.step5Measurements.sumOf { it.toDoubleOrNull() ?: 0.0 },
                        pyc = state.step9PyC,
                        comments = state.step9Comments,
                        onPycChange = onSetStep9PyC,
                        onCommentsChange = onSetStep9Comments,
                        onCaptureFinalThickness = { /* TODO: funcionalidad después */ },
                        onContinue = onContinue
                    )
                    else -> GenericFieldsContent(
                        fields = state.stepInfo?.fields.orEmpty(),
                        onTryContinue = { onContinue() } // no inputs en otros steps (por ahora)
                    )
                }
            }
        }
    }

    // ---- All Steps Sheet ----
    if (showAllSteps) {
        ModalBottomSheet(onDismissRequest = { showAllSteps = false }) {
            Text(
                text = "All Steps",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp),
                fontWeight = FontWeight.SemiBold
            )
            Column(Modifier.padding(bottom = 24.dp)) {
                (1..state.totalSteps).forEach { step ->
                    ListItem(
                        headlineContent = { Text("Step $step") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showAllSteps = false
                                onSelectStep(step)
                            }
                            .padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GenericFieldsContent(
    fields: List<Pair<String, String>>,
    onTryContinue: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        items(fields.size / 2 + fields.size % 2) { rowIndex ->
            val i = rowIndex * 2
            Row(Modifier.fillMaxWidth()) {
                fields.getOrNull(i)?.let { (k, v) ->
                    FioriKeyValueCell(
                        modifier = Modifier.weight(1f),
                        content = FioriKeyValueCellContent(key = k, value = v)
                    )
                }
                Spacer(Modifier.width(12.dp))
                fields.getOrNull(i + 1)?.let { (k, v) ->
                    FioriKeyValueCell(
                        modifier = Modifier.weight(1f),
                        content = FioriKeyValueCellContent(key = k, value = v)
                    )
                }
            }
        }
        item {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onTryContinue,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0A6ED1),           // SAP Blue
                    contentColor = Color.White                   // Texto blanco
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Continue")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun Step2Content(
    useType: String,
    insideDiameter: String,
    clearHorizontal: String,
    continueEnabled: Boolean,
    onInsideDiameterSelected: (String) -> Unit,
    onClearHorizontalChanged: (String) -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Fila con "Use" (fijo/disabled) y "Inside Diameter" (picker)
        Row(Modifier.fillMaxWidth()) {

            // ---- Use = EX (gris, no editable) ----
            TextField(
                value = useType,
                onValueChange = {},
                label = { Text("Use") },
                readOnly = true,
                enabled = false,
                colors = TextFieldDefaults.colors(
                    disabledContainerColor = Color(0xFFF2F2F2),  // gris claro estilo SAP Fiori
                    disabledTextColor = Color(0xFF6A6D70),       // gris medio SAP (texto)
                    disabledLabelColor = Color(0xFF6A6D70),      // mismo tono para el label
                    disabledIndicatorColor = Color.Transparent    // sin línea inferior visible
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )

            // ---- Inside Diameter (ListPicker) ----
            // IMPORTANTE: usar una variable de tipo List<String>
            val insideDiameterOptions = List(2) { if (it == 0) "20 pg" else "24 pg" }
            Box(Modifier.weight(1f)) {
                ListPicker(
                    stringItems = insideDiameterOptions,   // <<-- Lista de Strings
                    data = ListPickerData(
                        label = "Inside Diameter*",
                        hint = "Select a Inside Diameter",
                        pickerTitle = "Select inside diameter",
                        displayValue = insideDiameter,
                        isSingleSelect = true,
                        autoSaveSelection = true,
                        isRequired = true
                    ),
                    onSelectionUpdated = { sel ->
                        val v = sel.firstOrNull()?.let { insideDiameterOptions[it] } ?: ""
                        onInsideDiameterSelected(v)
                    }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ---- Clear Horizontal (texto libre, obligatorio) ----
        OutlinedTextField(
            value = clearHorizontal,
            onValueChange = onClearHorizontalChanged,
            label = { Text("Clear Horizontal*") },
            placeholder = { Text("Insert here") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        // ---- Continue (azul como Detail) ----
        Button(
            onClick = onContinue,
            enabled = continueEnabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0A6ED1),                // activo / enabled
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF0A6ED1).copy(alpha = 0.38f),
                disabledContentColor = Color.White.copy(alpha = 0.38f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Continue")
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun Step3ThicknessContent(
    tryCount: Int,
    rangeMin: Double,
    rangeMax: Double,
    unit: String,
    borderOp: String,
    center: String,
    borderMotriz: String,
    onBorderOpChanged: (String) -> Unit,
    onCenterChanged: (String) -> Unit,
    onBorderMotrizChanged: (String) -> Unit,
    onRetry: () -> Unit,
    onContinue: () -> Unit
) {
    val allFilled = borderOp.isNotBlank() && center.isNotBlank() && borderMotriz.isNotBlank()

    val opOk = borderOp.toDoubleOrNull()?.let { it in rangeMin..rangeMax } ?: false
    val centerOk = center.toDoubleOrNull()?.let { it in rangeMin..rangeMax } ?: false
    val motrizOk = borderMotriz.toDoubleOrNull()?.let { it in rangeMin..rangeMax } ?: false
    val allOk = allFilled && opOk && centerOk && motrizOk

    val continueLabel: String
    val continueEnabled: Boolean
    if (!allFilled) {
        continueLabel = "Continue"
        continueEnabled = false
    } else if (allOk) {
        continueLabel = "Continue"
        continueEnabled = true
    } else if (tryCount <= 3) {
        continueLabel = "Reintentar"
        continueEnabled = true       // permite sumar intento
    } else {
        continueLabel = "Solicitar Desviación"
        continueEnabled = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Encabezado: Try | Acceptance range
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Try", style = MaterialTheme.typography.bodyMedium)
                Text("$tryCount", style = MaterialTheme.typography.titleMedium)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Acceptance range", style = MaterialTheme.typography.bodyMedium)
                Text("${formatDecimal(rangeMin)} - ${formatDecimal(rangeMax)}", style = MaterialTheme.typography.titleMedium)
            }
        }

        Spacer(Modifier.height(12.dp))

        // Entradas
        ThicknessRow(
            label = "Border Op.",
            value = borderOp,
            onValueChange = onBorderOpChanged,
            ok = if (borderOp.isBlank()) null else opOk,
            unit = unit
        )
        ThicknessRow(
            label = "Center",
            value = center,
            onValueChange = onCenterChanged,
            ok = if (center.isBlank()) null else centerOk,
            unit = unit
        )
        ThicknessRow(
            label = "Border Motriz",
            value = borderMotriz,
            onValueChange = onBorderMotrizChanged,
            ok = if (borderMotriz.isBlank()) null else motrizOk,
            unit = unit
        )

        Spacer(Modifier.height(16.dp))

        // Botón principal
        Button(
            onClick = {
                if (allOk) {
                    onContinue()
                } else if (allFilled && tryCount < 3) {
                    onRetry() // suma intento, no navega
                }
            },
            enabled = continueEnabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0A6ED1),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF0A6ED1).copy(alpha = 0.38f),
                disabledContentColor = Color.White.copy(alpha = 0.38f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) { Text(continueLabel) }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ThicknessRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    ok: Boolean?,                // null = sin evaluar, true = OK, false = Error
    unit: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Izquierda: etiqueta + TextField
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text("0.00000") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Derecha: valor + estado
        Column(horizontalAlignment = Alignment.End) {
            val display = if (value.isBlank()) "-" else "${value}${unit}"
            val statusText = when (ok) {
                null -> ""
                true -> "OK"
                false -> "Error"
            }
            val statusColor = when (ok) {
                true -> Color(0xFF107E3E)      // verde
                false -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Text(display, color = statusColor, style = MaterialTheme.typography.titleMedium)
            if (statusText.isNotEmpty()) {
                Text(statusText, color = statusColor, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun Step4ThicknessValidationContent(
    required: Int,
    measurements: List<String>,
    rangeMin: Double,
    rangeMax: Double,
    unit: String,
    burrPercent: String,
    showErrors: Boolean,
    onAdd: () -> Unit,
    onChangeAt: (index: Int, value: String) -> Unit,
    onTryContinue: () -> Unit
) {
    val remaining = (required - measurements.size).coerceAtLeast(0)
    val canAdd = measurements.size < required

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Encabezados
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Remaining Attempts", style = MaterialTheme.typography.bodyMedium)
                Text("$remaining", style = MaterialTheme.typography.titleMedium)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Acceptance range", style = MaterialTheme.typography.bodyMedium)
                Text("${formatDecimal(rangeMin)} - ${formatDecimal(rangeMax)}", style = MaterialTheme.typography.titleMedium)
            }
        }

        Spacer(Modifier.height(12.dp))

        // % Burr (start) automático (solo lectura, gris)
        OutlinedTextField(
            value = burrPercent,
            onValueChange = {},
            label = { Text("% Burr (start)") },
            placeholder = { Text("placeholder text (optional)") },
            readOnly = true,
            enabled = false,
            colors = TextFieldDefaults.colors(
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        // ---- SOLO AQUÍ va el Row del título + Add ----
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Attempts", style = MaterialTheme.typography.titleSmall)
            TextButton(
                onClick = onAdd,
                enabled = canAdd,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0A6ED1),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF0A6ED1).copy(alpha = 0.38f),
                    disabledContentColor = Color.White.copy(alpha = 0.38f)
                ),
                )
                { Text("Add")
            }
        }
        // ---- FIN DEL ROW ----

        // Lista dinámica de intentos (debajo del Row)
        measurements.forEachIndexed { index, value ->
            Step4AttemptRow(
                label = "Attempt ${index + 1}",
                value = value,
                rangeMin = rangeMin,
                rangeMax = rangeMax,
                unit = unit,
                showErrors = showErrors,
                onValueChange = { onChangeAt(index, it) }
            )
        }

        Spacer(Modifier.height(16.dp))

        // Habilitación de Continue (todas llenas y válidas)
        val allFilled = measurements.size == required && measurements.all { it.isNotBlank() }
        val allValid = allFilled && measurements.all { v ->
            v.toDoubleOrNull()?.let { it in rangeMin..rangeMax } ?: false
        }

        Button(
            onClick = onTryContinue,
            enabled = allValid,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0A6ED1),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF0A6ED1).copy(alpha = 0.38f),
                disabledContentColor = Color.White.copy(alpha = 0.38f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) { Text("Continue") }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun Step4AttemptRow(
    label: String,
    value: String,
    rangeMin: Double,
    rangeMax: Double,
    unit: String,
    showErrors: Boolean,
    onValueChange: (String) -> Unit
) {
    val parsed = value.toDoubleOrNull()
    val ok = parsed?.let { it in rangeMin..rangeMax } ?: false
    val showState = showErrors || value.isNotBlank()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text("0.00000") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                isError = showErrors && (parsed == null || !ok)
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            val display = if (value.isBlank()) "-" else "${value}${unit}"
            val statusText = when {
                !showState -> ""
                parsed == null -> "Error"
                ok -> "OK"
                else -> "Error"
            }
            val statusColor = when {
                !showState -> MaterialTheme.colorScheme.onSurfaceVariant
                parsed != null && ok -> Color(0xFF107E3E)
                else -> MaterialTheme.colorScheme.error
            }
            Text(display, color = statusColor, style = MaterialTheme.typography.titleMedium)
            if (statusText.isNotEmpty()) {
                Text(statusText, color = statusColor, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun Step5WeightContent(
    required: Int,
    measurements: List<String>,
    rangeMin: Double,
    rangeMax: Double,
    unit: String,
    itsOk: Boolean,
    onToggleItsOk: (Boolean) -> Unit,
    onAdd: () -> Unit,
    onChangeAt: (index: Int, value: String) -> Unit,
    onTryContinue: () -> Unit
) {
    val remaining = (required - measurements.size).coerceAtLeast(0)
    val canAdd = measurements.size < required

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Encabezado: rango a la IZQUIERDA, checkbox a la DERECHA
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Weight range", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${formatDecimal(rangeMin)} - ${formatDecimal(rangeMax)} $unit",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("It's OK?")
                Spacer(Modifier.width(8.dp))
                Checkbox(checked = itsOk, onCheckedChange = onToggleItsOk)
            }
        }

        Spacer(Modifier.height(12.dp))

        // Remaining Attempts a la izquierda
        Text(
            "Remaining Attempts: $remaining",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(12.dp))

        // Título + Add
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Attempts", style = MaterialTheme.typography.titleSmall)
            TextButton(onClick = onAdd, enabled = canAdd) { Text("Add") }
        }

        // Lista dinámica
        measurements.forEachIndexed { index, value ->
            Step5AttemptRow(
                label = "Attempt ${index + 1}",
                value = value,
                rangeMin = rangeMin,
                rangeMax = rangeMax,
                unit = unit,
                onValueChange = { onChangeAt(index, it) }
            )
        }

        Spacer(Modifier.height(16.dp))

        // Continue (azul). Se habilita solo si están todos capturados (sin exigir estar en rango)
        val allFilled = measurements.size == required && measurements.all { it.isNotBlank() }

        Button(
            onClick = onTryContinue,
            enabled = allFilled,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0A6ED1),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF0A6ED1).copy(alpha = 0.38f),
                disabledContentColor = Color.White.copy(alpha = 0.38f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) { Text("Continue") }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun Step5AttemptRow(
    label: String,
    value: String,
    rangeMin: Double,
    rangeMax: Double,
    unit: String,
    onValueChange: (String) -> Unit
) {
    val parsed = value.toDoubleOrNull()
    val ok = parsed?.let { it in rangeMin..rangeMax } ?: false
    val showState = value.isNotBlank()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text("0.00") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            val display = if (value.isBlank()) "-" else "${value} $unit"
            val statusText = when {
                !showState -> ""
                parsed == null -> "Error"
                ok -> "OK"
                else -> "Out of range"
            }
            val statusColor = when {
                !showState -> MaterialTheme.colorScheme.onSurfaceVariant
                parsed != null && ok -> Color(0xFF107E3E)
                else -> MaterialTheme.colorScheme.error
            }
            Text(display, color = statusColor, style = MaterialTheme.typography.titleMedium)
            if (statusText.isNotEmpty()) {
                Text(statusText, color = statusColor, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun Step6SurfaceContent(
    issues: List<Boolean>,
    comment: String,
    onToggleIssue: (index: Int, checked: Boolean) -> Unit,
    onCommentChange: (String) -> Unit,
    onTryContinue: () -> Unit
) {
    // Nombres de los 9 issues en el orden de los switches
    val labels = remember {
        listOf(
            "Camber", "Scratch", "Marks on the surface",
            "Marks on the cutting edges", "Blade Brand", "Stains on the surface",
            "Stains/Rust", "Waviness", "Telescoping"
        )
    }
    val anyActive = issues.any { it }
    val continueEnabled = !anyActive || comment.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text("Issues", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))

        // Grid 3x3 de switches (3 columnas)
        Column {
            labels.chunked(3).forEachIndexed { rowIdx, row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEachIndexed { colIdx, title ->
                        val index = rowIdx * 3 + colIdx
                        IssueToggle(
                            title = title,
                            checked = issues.getOrNull(index) ?: false,
                            onCheckedChange = { onToggleIssue(index, it) },
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = if (colIdx < 2) 12.dp else 0.dp, bottom = 12.dp)
                        )
                    }
                }
            }
        }

        // Comentarios (obligatorio solo si hay algún issue activo)
        Spacer(Modifier.height(8.dp))
        val labelText = if (anyActive) "Comments*" else "Comments"
        val isError = anyActive && comment.isBlank()

        OutlinedTextField(
            value = comment,
            onValueChange = onCommentChange,
            label = { Text(labelText) },
            placeholder = { Text("Type your comment about an issue") },
            minLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp),
            isError = isError
        )
        if (isError) {
            Text(
                text = "Comments are required when any issue is active.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.height(16.dp))

        // Continue azul (habilitado según regla anterior)
        Button(
            onClick = onTryContinue,
            enabled = continueEnabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0A6ED1),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF0A6ED1).copy(alpha = 0.38f),
                disabledContentColor = Color.White.copy(alpha = 0.38f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) { Text("Continue") }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun IssueToggle(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun Step7NonCompliantContent(
    materialTapes: String,
    materialKg: String,
    rolloTapes: String,
    rolloKg: String,
    pycTapes: String,
    pycKg: String,
    onMaterialTapes: (String) -> Unit,
    onMaterialKg: (String) -> Unit,
    onRolloTapes: (String) -> Unit,
    onRolloKg: (String) -> Unit,
    onPyCTapes: (String) -> Unit,
    onPyCKg: (String) -> Unit,
    onTakePhotoMaterial: () -> Unit,
    onTakePhotoRollo: () -> Unit,
    onContinue: () -> Unit
) {
    // diálogo local para confirmar “fotografía guardada”
    var showPhotoSaved by remember { mutableStateOf(false) }

    // Totales calculados al vuelo
    val totalTapes = listOf(materialTapes, rolloTapes, pycTapes)
        .sumOf { it.toIntOrNull() ?: 0 }
    val totalKg = listOf(materialKg, rolloKg, pycKg)
        .sumOf { it.toDoubleOrNull() ?: 0.0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Encabezado de columnas
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Spacer(Modifier.width(120.dp)) // deja espacio para las labels de la izquierda
            Text("Number of tapes", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            Text("KG", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))

        // Fila: Material (con cámara)
        Step7RowWithCamera(
            label = "Material",
            onCamera = {
                // aquí iría la apertura real de cámara (ActivityResult); por ahora:
                onTakePhotoMaterial()
                showPhotoSaved = true
            },
            tapesValue = materialTapes,
            onTapesChange = onMaterialTapes,
            kgValue = materialKg,
            onKgChange = onMaterialKg
        )

        // Fila: Rollo (con cámara)
        Step7RowWithCamera(
            label = "Rollo",
            onCamera = {
                onTakePhotoRollo()
                showPhotoSaved = true
            },
            tapesValue = rolloTapes,
            onTapesChange = onRolloTapes,
            kgValue = rolloKg,
            onKgChange = onRolloKg
        )

        // Fila: PyC (sin cámara)
        Step7Row(
            label = "PyC",
            tapesValue = pycTapes,
            onTapesChange = onPyCTapes,
            kgValue = pycKg,
            onKgChange = onPyCKg
        )

        // Fila TOTAL (read-only)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Total", modifier = Modifier.width(120.dp))
            OutlinedTextField(
                value = totalTapes.toString(),
                onValueChange = {},
                enabled = false,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
            OutlinedTextField(
                value = String.format("%.2f", totalKg),
                onValueChange = {},
                enabled = false,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))

        // Continue (siempre permitido; campos pueden quedar vacíos)
        Button(
            onClick = onContinue,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0A6ED1),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF0A6ED1).copy(alpha = 0.38f),
                disabledContentColor = Color.White.copy(alpha = 0.38f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) { Text("Continue") }

        Spacer(Modifier.height(16.dp))
    }

    // Alerta de fotografía guardada
    if (showPhotoSaved) {
        AlertDialog(
            onDismissRequest = { showPhotoSaved = false },
            confirmButton = {
                TextButton(onClick = { showPhotoSaved = false }) { Text("OK") }
            },
            title = { Text("Información") },
            text = { Text("Fotografía guardada") }
        )
    }
}

@Composable
private fun Step7RowWithCamera(
    label: String,
    onCamera: () -> Unit,
    tapesValue: String,
    onTapesChange: (String) -> Unit,
    kgValue: String,
    onKgChange: (String) -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.width(120.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, modifier = Modifier.weight(1f))
            IconButton(onClick = onCamera) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = "Abrir cámara",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        OutlinedTextField(
            value = tapesValue,
            onValueChange = onTapesChange,
            placeholder = { Text("placeholder text (optional)") },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        OutlinedTextField(
            value = kgValue,
            onValueChange = onKgChange,
            placeholder = { Text("placeholder text (optional)") },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun Step7Row(
    label: String,
    tapesValue: String,
    onTapesChange: (String) -> Unit,
    kgValue: String,
    onKgChange: (String) -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.width(120.dp))
        OutlinedTextField(
            value = tapesValue,
            onValueChange = onTapesChange,
            placeholder = { Text("placeholder text (optional)") },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        OutlinedTextField(
            value = kgValue,
            onValueChange = onKgChange,
            placeholder = { Text("placeholder text (optional)") },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun Step8StatusContent(
    accepted: Boolean,
    comments: String,
    onToggleAccepted: (Boolean) -> Unit,
    onCommentsChange: (String) -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Accepted / Rejected
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text("Accepted / Rejected", modifier = Modifier.padding(end = 12.dp))
                Switch(checked = accepted, onCheckedChange = onToggleAccepted)
            }
            // Comments (opcional)
            Column(modifier = Modifier.weight(1f)) {
                Text("Comments", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = comments,
                    onValueChange = onCommentsChange,
                    placeholder = { Text("placeholder text (optional)") },
                    minLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Continue SIEMPRE habilitado (no hay validaciones obligatorias)
        Button(
            onClick = onContinue,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0A6ED1),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF0A6ED1).copy(alpha = 0.38f),
                disabledContentColor = Color.White.copy(alpha = 0.38f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) { Text("Continue") }

        Spacer(Modifier.height(16.dp))
    }
}


@Composable
private fun Step9ResultContent(
    orderNumber: String,
    tapesCount: Int,
    kilograms: Double,
    totalWeightPT: Double,
    pyc: String,
    comments: String,
    onPycChange: (String) -> Unit,
    onCommentsChange: (String) -> Unit,
    onCaptureFinalThickness: () -> Unit,
    onContinue: () -> Unit
) {
    val desorille = kilograms - totalWeightPT

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text("ID", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = orderNumber,
                    onValueChange = {},
                    enabled = false,
                    placeholder = { Text("User entered text") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text("Number of tapes", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = tapesCount.toString(),
                    onValueChange = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Column(Modifier.weight(1f)) {
                Text("Kilograms", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = formatKg(kilograms),
                    onValueChange = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text("Total Weight PT", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = formatKg(totalWeightPT),
                    onValueChange = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text("Desorille", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = formatKg(desorille),
                    onValueChange = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Column(Modifier.weight(1f)) {
                Text("P y C", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = pyc,
                    onValueChange = onPycChange,
                    placeholder = { Text("placeholder text (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(2f).padding(end = 12.dp)) {
                Text("Comments", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = comments,
                    onValueChange = onCommentsChange,
                    minLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp)
                )
            }
            Button(
                onClick = onCaptureFinalThickness,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0A6ED1),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF0A6ED1).copy(alpha = 0.38f),
                    disabledContentColor = Color.White.copy(alpha = 0.38f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) { Text("Capture Final Thickness") }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onContinue, // sin restricciones
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0A6ED1),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF0A6ED1).copy(alpha = 0.38f),
                disabledContentColor = Color.White.copy(alpha = 0.38f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) { Text("Continue") }

        Spacer(Modifier.height(16.dp))
    }
}

private fun formatKg(v: Double): String = "%,.2f".format(v)


private fun formatDecimal(value: Double): String = String.format("%.4f", value)

/** HH:mm:ss */
private fun formatHms(ms: Long): String {
    val totalSec = (ms / 1000).toInt()
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return "%02d:%02d:%02d".format(h, m, s)
}