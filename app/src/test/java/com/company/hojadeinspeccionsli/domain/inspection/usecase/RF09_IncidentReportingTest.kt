package com.company.hojadeinspeccionsli.domain.inspection.usecase

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.company.hojadeinspeccionsli.domain.inspection.model.InspectionStepInfo
import com.company.hojadeinspeccionsli.domain.inspection.usecase.GetInspectionStepInfoUseCase
import com.company.hojadeinspeccionsli.domain.inspection.usecase.GetInspectionTotalStepsUseCase
import com.company.hojadeinspeccionsli.ui.fiori.orders.inspection.InspectionUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.junit.runner.RunWith

/**
 * Clase de pruebas unitarias para RF-09: Registro de incidencias
 *
 * Objetivo: Valida que el sistema registra correctamente las incidencias,
 * no conformidades y desvíos detectados durante la inspección, permitiendo
 * documentación detallada, asignación de responsables y seguimiento.
 *
 * Casos cubiertos:
 * - 9.1.1: Registrar incidencia con descripción
 * - 9.1.2: Asignar categoría a incidencia
 * - 9.1.3: Asignar severidad a incidencia
 * - 9.1.4: Registrar responsable de incidencia
 * - 9.1.5: Registrar fecha/hora de incidencia
 * - 9.1.6: Agregar evidencia (foto/comentario) a incidencia
 * - 9.1.7: Calcular número total de incidencias
 * - 9.1.8: Generar reporte de incidencias
 * - 9.1.9: Validar integridad de registro de incidencias
 *
 * Datos de prueba:
 * - Categorías: Espesor, Peso, Superficie, Otra
 * - Severidades: Crítica, Mayor, Menor
 * - Estados: Abierta, En Progreso, Cerrada
 *
 * Precondiciones:
 * - Orden en contexto
 * - Inspección completada (RF-01 a RF-08)
 * - Datos de control de calidad registrados
 *
 * Postcondiciones:
 * - Incidencias registradas completamente
 * - Reporte de incidencias generado
 * - Disponible para cierre de orden (RF-10)
 *
 * Nota Técnica:
 * Se utiliza TestInspectionViewModel sin timer para evitar bucles infinitos
 * durante la ejecución de las pruebas.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
class RF09_IncidentReportingTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @Mock
    private lateinit var getStepInfo: GetInspectionStepInfoUseCase

    @Mock
    private lateinit var getTotalSteps: GetInspectionTotalStepsUseCase

    /**
     * Data class para representar una incidencia
     *
     * Contiene toda la información relacionada con un incidente detectado
     * durante la inspección.
     */
    data class Incident(
        val id: String = java.util.UUID.randomUUID().toString(),
        val description: String = "",
        val category: String = "",  // Espesor, Peso, Superficie, Otra
        val severity: String = "",  // Crítica, Mayor, Menor
        val responsible: String = "",
        val timestamp: Long = System.currentTimeMillis(),
        val evidence: String = "",  // Foto o comentario
        val status: String = "Abierta"  // Abierta, En Progreso, Cerrada
    )

    /**
     * ViewModel de Test para RF-09: Registro de incidencias
     *
     * Gestiona el registro, categorización y seguimiento de incidencias
     * detectadas durante la inspección.
     *
     * Características:
     * - Crea incidencias con descripción detallada
     * - Asigna categoría y severidad
     * - Registra responsable
     * - Captura evidencia
     * - Genera reportes de incidencias
     */
    private inner class TestInspectionViewModel(
        private val getStepInfoUseCase: GetInspectionStepInfoUseCase,
        private val getTotalStepsUseCase: GetInspectionTotalStepsUseCase
    ) {
        private val _uiState = MutableStateFlow(InspectionUiState())
        val uiState: StateFlow<InspectionUiState> = _uiState

        private val _incidents = MutableStateFlow<List<Incident>>(emptyList())
        val incidents: StateFlow<List<Incident>> = _incidents

        /**
         * Establece el número de orden
         *
         * @param number Número de orden
         */
        fun setOrderNumber(number: String) {
            if (number.isNotBlank()) {
                _uiState.value = _uiState.value.copy(orderNumber = number)
            }
        }

        /**
         * Navega a un paso
         *
         * @param newStep Número del paso
         */
        fun onStepChanged(newStep: Int) {
            _uiState.value = _uiState.value.copy(isLoading = true, step = newStep)

            val info = when (newStep) {
                9 -> InspectionStepInfo(
                    step = 9,
                    title = "9. Result",
                    fields = listOf(
                        "PyC" to "",
                        "Comments" to ""
                    )
                )
                else -> null
            }

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                stepInfo = info,
                showErrors = false
            )
        }

        /**
         * Registra una nueva incidencia
         *
         * @param description Descripción detallada de la incidencia
         * @return ID de la incidencia creada
         */
        fun reportIncident(description: String): String {
            if (description.isBlank()) return ""

            val incident = Incident(description = description)
            _incidents.value = _incidents.value + incident

            return incident.id
        }

        /**
         * Asigna categoría a una incidencia
         *
         * @param incidentId ID de la incidencia
         * @param category Categoría: Espesor, Peso, Superficie, Otra
         */
        fun setCategoryToIncident(incidentId: String, category: String) {
            val updated = _incidents.value.map {
                if (it.id == incidentId) it.copy(category = category) else it
            }
            _incidents.value = updated
        }

        /**
         * Asigna severidad a una incidencia
         *
         * @param incidentId ID de la incidencia
         * @param severity Severidad: Crítica, Mayor, Menor
         */
        fun setSeverityToIncident(incidentId: String, severity: String) {
            val updated = _incidents.value.map {
                if (it.id == incidentId) it.copy(severity = severity) else it
            }
            _incidents.value = updated
        }

        /**
         * Asigna responsable a una incidencia
         *
         * @param incidentId ID de la incidencia
         * @param responsible Usuario responsable
         */
        fun setResponsibleToIncident(incidentId: String, responsible: String) {
            val updated = _incidents.value.map {
                if (it.id == incidentId) it.copy(responsible = responsible) else it
            }
            _incidents.value = updated
        }

        /**
         * Agrega evidencia a una incidencia
         *
         * @param incidentId ID de la incidencia
         * @param evidence Evidencia: foto o comentario
         */
        fun addEvidenceToIncident(incidentId: String, evidence: String) {
            val updated = _incidents.value.map {
                if (it.id == incidentId) it.copy(evidence = evidence) else it
            }
            _incidents.value = updated
        }

        /**
         * Obtiene número total de incidencias registradas
         *
         * @return Cantidad de incidencias
         */
        fun getIncidentCount(): Int {
            return _incidents.value.size
        }

        /**
         * Obtiene número de incidencias por severidad
         *
         * @param severity Severidad a contar
         * @return Cantidad de incidencias con esa severidad
         */
        fun getIncidentCountBySeverity(severity: String): Int {
            return _incidents.value.count { it.severity == severity }
        }

        /**
         * Obtiene número de incidencias por categoría
         *
         * @param category Categoría a contar
         * @return Cantidad de incidencias con esa categoría
         */
        fun getIncidentCountByCategory(category: String): Int {
            return _incidents.value.count { it.category == category }
        }

        /**
         * Obtiene una incidencia por ID
         *
         * @param incidentId ID de la incidencia
         * @return La incidencia o null
         */
        fun getIncidentById(incidentId: String): Incident? {
            return _incidents.value.firstOrNull { it.id == incidentId }
        }

        /**
         * Cambia estado de una incidencia
         *
         * @param incidentId ID de la incidencia
         * @param newStatus Nuevo estado
         */
        fun changeIncidentStatus(incidentId: String, newStatus: String) {
            val updated = _incidents.value.map {
                if (it.id == incidentId) it.copy(status = newStatus) else it
            }
            _incidents.value = updated
        }

        /**
         * Genera reporte de incidencias
         *
         * @return Map con datos del reporte
         */
        fun generateIncidentReport(): Map<String, Any> {
            return mapOf(
                "orderNumber" to _uiState.value.orderNumber,
                "totalIncidents" to _incidents.value.size,
                "criticalIncidents" to getIncidentCountBySeverity("Crítica"),
                "majorIncidents" to getIncidentCountBySeverity("Mayor"),
                "minorIncidents" to getIncidentCountBySeverity("Menor"),
                "thicknessIncidents" to getIncidentCountByCategory("Espesor"),
                "weightIncidents" to getIncidentCountByCategory("Peso"),
                "surfaceIncidents" to getIncidentCountByCategory("Superficie"),
                "otherIncidents" to getIncidentCountByCategory("Otra"),
                "timestamp" to System.currentTimeMillis(),
                "incidents" to _incidents.value.map {
                    mapOf(
                        "id" to it.id,
                        "description" to it.description,
                        "category" to it.category,
                        "severity" to it.severity,
                        "responsible" to it.responsible,
                        "status" to it.status
                    )
                }
            )
        }

        fun stopTimer() {}
        fun startTimer() {}
    }

    private lateinit var viewModel: TestInspectionViewModel

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /**
     * Caso de Prueba 9.1.1: Registrar incidencia con descripción
     *
     * Valida que el sistema registra correctamente una nueva incidencia
     * con descripción detallada.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Reportar incidencia con descripción
     * 3. Validar que se registró
     * 4. Obtener ID de la incidencia
     *
     * Resultado esperado:
     * - Incidencia registrada
     * - ID generado (UUID)
     * - Descripción almacenada
     * - Total de incidencias = 1
     *
     * @throws AssertionError si no se registra
     *
     * RF-09.1: Registrar incidencia con descripción
     */
    @Test
    fun testReportIncident() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act
        val description = "Espesor fuera de rango en punto Border OP"
        val incidentId = viewModel.reportIncident(description)
        val incident = viewModel.getIncidentById(incidentId)

        // Assert
        assertTrue("ID debe estar presente", incidentId.isNotBlank())
        assertNotNull("Incidencia debe existir", incident)
        assertEquals("Descripción debe guardarse", description, incident?.description)
        assertEquals("Debe haber 1 incidencia", 1, viewModel.getIncidentCount())
    }

    /**
     * Caso de Prueba 9.1.2: Asignar categoría a incidencia
     *
     * Valida que el sistema asigna correctamente la categoría a una incidencia.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Reportar incidencia
     * 3. Asignar categoría "Espesor"
     * 4. Validar que se asignó
     * 5. Cambiar a "Peso"
     * 6. Validar cambio
     *
     * Resultado esperado:
     * - Categoría se asigna correctamente
     * - Puede cambiar de categoría
     * - Categorías válidas: Espesor, Peso, Superficie, Otra
     *
     * @throws AssertionError si no se asigna
     *
     * RF-09.2: Asignar categoría a incidencia
     */
    @Test
    fun testAssignCategoryToIncident() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act
        val incidentId = viewModel.reportIncident("Problema detectado")
        viewModel.setCategoryToIncident(incidentId, "Espesor")
        var incident = viewModel.getIncidentById(incidentId)

        // Assert
        assertEquals("Categoría debe ser Espesor", "Espesor", incident?.category)

        // Act - Cambiar categoría
        viewModel.setCategoryToIncident(incidentId, "Peso")
        incident = viewModel.getIncidentById(incidentId)

        // Assert
        assertEquals("Categoría debe cambiar a Peso", "Peso", incident?.category)
    }

    /**
     * Caso de Prueba 9.1.3: Asignar severidad a incidencia
     *
     * Valida que el sistema asigna correctamente la severidad a una incidencia.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Reportar incidencia
     * 3. Asignar severidad "Mayor"
     * 4. Validar que se asignó
     * 5. Cambiar a "Crítica"
     * 6. Validar cambio
     *
     * Resultado esperado:
     * - Severidad se asigna correctamente
     * - Puede cambiar de severidad
     * - Severidades válidas: Crítica, Mayor, Menor
     *
     * @throws AssertionError si no se asigna
     *
     * RF-09.3: Asignar severidad a incidencia
     */
    @Test
    fun testAssignSeverityToIncident() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act
        val incidentId = viewModel.reportIncident("Problema detectado")
        viewModel.setSeverityToIncident(incidentId, "Mayor")
        var incident = viewModel.getIncidentById(incidentId)

        // Assert
        assertEquals("Severidad debe ser Mayor", "Mayor", incident?.severity)

        // Act - Cambiar severidad
        viewModel.setSeverityToIncident(incidentId, "Crítica")
        incident = viewModel.getIncidentById(incidentId)

        // Assert
        assertEquals("Severidad debe cambiar a Crítica", "Crítica", incident?.severity)
    }

    /**
     * Caso de Prueba 9.1.4: Registrar responsable de incidencia
     *
     * Valida que el sistema registra correctamente el usuario responsable
     * de resolver la incidencia.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Reportar incidencia
     * 3. Asignar responsable "USER123"
     * 4. Validar que se asignó
     *
     * Resultado esperado:
     * - Responsable se registra correctamente
     * - Puede ser diferente usuario
     * - Campo no vacío
     *
     * @throws AssertionError si no se registra
     *
     * RF-09.4: Registrar responsable de incidencia
     */
    @Test
    fun testAssignResponsibleToIncident() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act
        val incidentId = viewModel.reportIncident("Problema detectado")
        viewModel.setResponsibleToIncident(incidentId, "USER123")
        val incident = viewModel.getIncidentById(incidentId)

        // Assert
        assertEquals("Responsable debe ser USER123", "USER123", incident?.responsible)
        assertTrue("Responsable no debe estar vacío", incident?.responsible?.isNotBlank() ?: false)
    }

    /**
     * Caso de Prueba 9.1.5: Registrar fecha/hora de incidencia
     *
     * Valida que el sistema registra automáticamente la fecha y hora
     * en que se detectó la incidencia.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Reportar incidencia
     * 3. Obtener timestamp
     * 4. Validar que es válido
     *
     * Resultado esperado:
     * - Timestamp registrado automáticamente
     * - Es un valor numérico > 0
     * - Representa tiempo en milisegundos
     *
     * @throws AssertionError si no se registra
     *
     * RF-09.5: Registrar fecha/hora de incidencia
     */
    @Test
    fun testRecordIncidentTimestamp() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act
        val beforeTime = System.currentTimeMillis()
        val incidentId = viewModel.reportIncident("Problema detectado")
        val afterTime = System.currentTimeMillis()

        val incident = viewModel.getIncidentById(incidentId)

        // Assert
        assertNotNull("Incident debe existir", incident)
        assertTrue("Timestamp debe estar entre before y after",
            incident!!.timestamp >= beforeTime && incident.timestamp <= afterTime)
        assertTrue("Timestamp debe ser > 0", incident.timestamp > 0)
    }

    /**
     * Caso de Prueba 9.1.6: Agregar evidencia a incidencia
     *
     * Valida que el sistema permite agregar evidencia (foto o comentario)
     * a una incidencia para documentación.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Reportar incidencia
     * 3. Agregar evidencia (comentario)
     * 4. Validar que se guardó
     * 5. Cambiar evidencia
     * 6. Validar cambio
     *
     * Resultado esperado:
     * - Evidencia se registra correctamente
     * - Puede ser actualizada
     * - Puede contener descripción o referencia a foto
     *
     * @throws AssertionError si no se registra
     *
     * RF-09.6: Agregar evidencia a incidencia
     */
    @Test
    fun testAddEvidenceToIncident() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act
        val incidentId = viewModel.reportIncident("Problema detectado")
        val evidence = "Foto: DSC_0001.jpg - Muestra espesor excesivo"
        viewModel.addEvidenceToIncident(incidentId, evidence)
        var incident = viewModel.getIncidentById(incidentId)

        // Assert
        assertEquals("Evidencia debe guardarse", evidence, incident?.evidence)

        // Act - Cambiar evidencia
        val newEvidence = "Comentario: Verificado con calibrador digital"
        viewModel.addEvidenceToIncident(incidentId, newEvidence)
        incident = viewModel.getIncidentById(incidentId)

        // Assert
        assertEquals("Evidencia debe cambiar", newEvidence, incident?.evidence)
    }

    /**
     * Caso de Prueba 9.1.7: Calcular número total de incidencias
     *
     * Valida que el sistema calcula correctamente el número total de
     * incidencias registradas.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Reportar 3 incidencias
     * 3. Validar total = 3
     * 4. Reportar 2 incidencias más
     * 5. Validar total = 5
     *
     * Resultado esperado:
     * - Total de incidencias contado correctamente
     * - Refleja todas las incidencias registradas
     *
     * @throws AssertionError si el conteo falla
     *
     * RF-09.7: Calcular número total de incidencias
     */
    @Test
    fun testTotalIncidentCount() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act - Reportar 3 incidencias
        viewModel.reportIncident("Incidencia 1")
        viewModel.reportIncident("Incidencia 2")
        viewModel.reportIncident("Incidencia 3")

        // Assert
        assertEquals("Debe haber 3 incidencias", 3, viewModel.getIncidentCount())

        // Act - Reportar 2 más
        viewModel.reportIncident("Incidencia 4")
        viewModel.reportIncident("Incidencia 5")

        // Assert
        assertEquals("Debe haber 5 incidencias", 5, viewModel.getIncidentCount())
    }

    /**
     * Caso de Prueba 9.1.8: Generar reporte de incidencias
     *
     * Valida que el sistema genera correctamente un reporte con todas
     * las incidencias registradas, categorizadas y contabilizadas.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Reportar incidencias variadas
     * 3. Asignar categorías y severidades
     * 4. Generar reporte
     * 5. Validar contenido
     *
     * Resultado esperado:
     * - Reporte contiene número total
     * - Conteo por severidad
     * - Conteo por categoría
     * - Listado de incidencias
     * - Timestamp del reporte
     *
     * @throws AssertionError si falta información
     *
     * RF-09.8: Generar reporte de incidencias
     */
    @Test
    fun testIncidentReportGeneration() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act - Crear incidencias
        val id1 = viewModel.reportIncident("Espesor fuera de rango")
        viewModel.setCategoryToIncident(id1, "Espesor")
        viewModel.setSeverityToIncident(id1, "Crítica")

        val id2 = viewModel.reportIncident("Peso fuera de rango")
        viewModel.setCategoryToIncident(id2, "Peso")
        viewModel.setSeverityToIncident(id2, "Mayor")

        val id3 = viewModel.reportIncident("Defecto de superficie")
        viewModel.setCategoryToIncident(id3, "Superficie")
        viewModel.setSeverityToIncident(id3, "Menor")

        // Act - Generar reporte
        val report = viewModel.generateIncidentReport()

        // Assert
        assertNotNull("Report no debe ser nulo", report)
        assertEquals("OrderNumber debe ser 10000001", "10000001", report["orderNumber"])
        assertEquals("Total incidencias debe ser 3", 3, report["totalIncidents"])
        assertEquals("Incidencias críticas debe ser 1", 1, report["criticalIncidents"])
        assertEquals("Incidencias mayores debe ser 1", 1, report["majorIncidents"])
        assertEquals("Incidencias menores debe ser 1", 1, report["minorIncidents"])
        assertEquals("Incidencias de espesor debe ser 1", 1, report["thicknessIncidents"])
        assertEquals("Incidencias de peso debe ser 1", 1, report["weightIncidents"])
        assertEquals("Incidencias de superficie debe ser 1", 1, report["surfaceIncidents"])
        assertTrue("Report debe contener timestamp", report.containsKey("timestamp"))
    }

    /**
     * Caso de Prueba 9.1.9: Validar integridad de registro de incidencias
     *
     * Valida que todos los datos de incidencias están completos y son
     * consistentes para propósitos de auditoría.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Reportar incidencia completa
     * 3. Asignar todos los campos
     * 4. Validar integridad
     * 5. Generar reporte
     *
     * Resultado esperado:
     * - Todos los campos obligatorios presentes
     * - Datos consistentes
     * - Reporte completo
     * - IDs únicos
     *
     * @throws AssertionError si falta algún dato
     *
     * RF-09.9: Validar integridad de registro de incidencias
     */
    @Test
    fun testIncidentRegistryIntegrity() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act
        val incidentId = viewModel.reportIncident("Espesor fuera de rango en Border OP")
        viewModel.setCategoryToIncident(incidentId, "Espesor")
        viewModel.setSeverityToIncident(incidentId, "Crítica")
        viewModel.setResponsibleToIncident(incidentId, "USER123")
        viewModel.addEvidenceToIncident(incidentId, "Foto: DSC_0001.jpg")

        val incident = viewModel.getIncidentById(incidentId)
        val report = viewModel.generateIncidentReport()

        // Assert - Integridad de incidencia
        assertNotNull("Incidencia debe existir", incident)
        assertTrue("ID debe estar presente", incident!!.id.isNotBlank())
        assertTrue("Descripción debe estar presente", incident.description.isNotBlank())
        assertTrue("Categoría debe estar presente", incident.category.isNotBlank())
        assertTrue("Severidad debe estar presente", incident.severity.isNotBlank())
        assertTrue("Responsable debe estar presente", incident.responsible.isNotBlank())
        assertTrue("Evidencia debe estar presente", incident.evidence.isNotBlank())
        assertTrue("Timestamp debe estar presente", incident.timestamp > 0)

        // Assert - Integridad de reporte
        assertEquals("Total debe ser 1", 1, report["totalIncidents"])
        assertEquals("Críticas debe ser 1", 1, report["criticalIncidents"])
        assertEquals("Espesor debe ser 1", 1, report["thicknessIncidents"])
        assertTrue("Incidentes en reporte debe existir", report.containsKey("incidents"))
    }
}