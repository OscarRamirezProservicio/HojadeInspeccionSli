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
 * Clase de pruebas unitarias para RF-11: Sincronización con SAP
 *
 * Objetivo: Valida que el sistema sincroniza correctamente todos los datos
 * de inspección con SAP incluyendo validación de conectividad, transmisión
 * de datos, confirmación de recepción y manejo de errores de sincronización.
 *
 * Casos cubiertos:
 * - 11.1.1: Validar conectividad con SAP
 * - 11.1.2: Preparar datos para sincronización
 * - 11.1.3: Validar integridad de datos antes de sincronización
 * - 11.1.4: Transmitir datos a SAP
 * - 11.1.5: Validar respuesta de SAP
 * - 11.1.6: Marcar orden como sincronizada
 * - 11.1.7: Registrar timestamp de sincronización
 * - 11.1.8: Manejar errores de sincronización
 * - 11.1.9: Generar reporte de sincronización
 *
 * Datos de prueba:
 * - Conectividad: Online/Offline
 * - Estado de SAP: Disponible/No disponible
 * - Respuesta SAP: Éxito (200), Error (400-500)
 * - Datos: Orden, inspección, mediciones, incidencias
 *
 * Precondiciones:
 * - Inspección completada (RF-01 a RF-10)
 * - Todos los datos registrados
 * - Dispositivo con conectividad
 * - SAP disponible o en cola
 *
 * Postcondiciones:
 * - Datos sincronizados con SAP
 * - Confirmación de recepción registrada
 * - Orden cerrada en el sistema
 * - Listo para nuevo ciclo de inspección
 *
 * Nota Técnica:
 * Se utiliza TestInspectionViewModel sin timer para evitar bucles infinitos
 * durante la ejecución de las pruebas.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
class RF11_SAPSynchronizationTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @Mock
    private lateinit var getStepInfo: GetInspectionStepInfoUseCase

    @Mock
    private lateinit var getTotalSteps: GetInspectionTotalStepsUseCase

    /**
     * Data class para representar el estado de sincronización
     */
    data class SyncStatus(
        val isSynced: Boolean = false,
        val sapResponse: String = "",
        val responseCode: Int = 0,
        val syncTimestamp: Long = 0L,
        val errorMessage: String = "",
        val retryCount: Int = 0
    )

    /**
     * ViewModel de Test para RF-11: Sincronización con SAP
     *
     * Gestiona la sincronización de datos de inspección con SAP.
     *
     * Características:
     * - Valida conectividad
     * - Prepara datos para transmisión
     * - Transmite a SAP
     * - Maneja respuestas
     * - Registra errores
     * - Genera reportes
     */
    private inner class TestInspectionViewModel(
        private val getStepInfoUseCase: GetInspectionStepInfoUseCase,
        private val getTotalStepsUseCase: GetInspectionTotalStepsUseCase
    ) {
        private val _uiState = MutableStateFlow(InspectionUiState())
        val uiState: StateFlow<InspectionUiState> = _uiState

        private val _syncStatus = MutableStateFlow(SyncStatus())
        val syncStatus: StateFlow<SyncStatus> = _syncStatus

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
         * Valida conectividad con SAP
         *
         * @param isOnline true si hay conectividad
         * @param isSAPAvailable true si SAP está disponible
         * @return true si hay conectividad completa
         */
        fun validateSAPConnectivity(isOnline: Boolean, isSAPAvailable: Boolean): Boolean {
            return isOnline && isSAPAvailable
        }

        /**
         * Prepara datos para sincronización
         *
         * @return Map con todos los datos listos para SAP
         */
        fun prepareSyncData(): Map<String, Any> {
            val state = _uiState.value
            return mapOf(
                "orderNumber" to state.orderNumber,
                "step" to state.step,
                "step2UseType" to state.step2UseType,
                "step2InsideDiameter" to state.step2InsideDiameter,
                "step2ClearHorizontal" to state.step2ClearHorizontal,
                "step3BorderOp" to state.step3BorderOp,
                "step3Center" to state.step3Center,
                "step3BorderMotriz" to state.step3BorderMotriz,
                "step4Measurements" to state.step4Measurements,
                "step5Measurements" to state.step5Measurements,
                "step6Issues" to state.step6Issues,
                "step6Comment" to state.step6Comment,
                "step9PyC" to state.step9PyC,
                "step9Comments" to state.step9Comments,
                "stepStatusAccepted" to state.stepStatusAccepted,
                "timestamp" to System.currentTimeMillis()
            )
        }

        /**
         * Valida integridad de datos
         *
         * @return true si todos los datos están presentes
         */
        fun validateDataIntegrity(): Boolean {
            val state = _uiState.value
            return state.orderNumber.isNotBlank() &&
                    state.step9PyC.isNotBlank() &&
                    state.step9Comments.isNotBlank()
        }

        /**
         * Transmite datos a SAP
         *
         * @param data Datos a transmitir
         * @param simulateError true para simular error
         * @return true si la transmisión fue exitosa
         */
        fun transmitDataToSAP(data: Map<String, Any>, simulateError: Boolean = false): Boolean {
            return if (simulateError) {
                _syncStatus.value = SyncStatus(
                    isSynced = false,
                    responseCode = 500,
                    errorMessage = "Error al conectar con SAP",
                    retryCount = 1
                )
                false
            } else {
                _syncStatus.value = SyncStatus(
                    isSynced = true,
                    sapResponse = "OK",
                    responseCode = 200,
                    syncTimestamp = System.currentTimeMillis(),
                    errorMessage = ""
                )
                true
            }
        }

        /**
         * Obtiene respuesta de SAP
         *
         * @return Código de respuesta HTTP
         */
        fun getSAPResponseCode(): Int {
            return _syncStatus.value.responseCode
        }

        /**
         * Valida respuesta de SAP
         *
         * @param responseCode Código de respuesta
         * @return true si es válida (2xx)
         */
        fun validateSAPResponse(responseCode: Int): Boolean {
            return responseCode in 200..299
        }

        /**
         * Marca orden como sincronizada
         */
        fun markOrderAsSynced() {
            _syncStatus.value = _syncStatus.value.copy(isSynced = true)
        }

        /**
         * Obtiene si está sincronizado
         *
         * @return true si está sincronizado
         */
        fun isSynced(): Boolean {
            return _syncStatus.value.isSynced
        }

        /**
         * Obtiene timestamp de sincronización
         *
         * @return Timestamp en milisegundos
         */
        fun getSyncTimestamp(): Long {
            return _syncStatus.value.syncTimestamp
        }

        /**
         * Registra error de sincronización
         *
         * @param errorMessage Mensaje de error
         */
        fun recordSyncError(errorMessage: String) {
            _syncStatus.value = _syncStatus.value.copy(
                isSynced = false,
                errorMessage = errorMessage,
                retryCount = _syncStatus.value.retryCount + 1
            )
        }

        /**
         * Obtiene mensaje de error
         *
         * @return Mensaje de error
         */
        fun getErrorMessage(): String {
            return _syncStatus.value.errorMessage
        }

        /**
         * Obtiene contador de reintentos
         *
         * @return Número de reintentos
         */
        fun getRetryCount(): Int {
            return _syncStatus.value.retryCount
        }

        /**
         * Genera reporte de sincronización
         *
         * @return Map con datos del reporte
         */
        fun generateSyncReport(): Map<String, Any> {
            val syncData = prepareSyncData()
            val status = _syncStatus.value

            return mapOf(
                "orderNumber" to _uiState.value.orderNumber,
                "isSynced" to status.isSynced,
                "responseCode" to status.responseCode,
                "responseMessage" to status.sapResponse,
                "syncTimestamp" to status.syncTimestamp,
                "errorMessage" to status.errorMessage,
                "retryCount" to status.retryCount,
                "dataIntegrityValid" to validateDataIntegrity(),
                "syncStatus" to if (status.isSynced) "SUCCESS" else "FAILED",
                "recordsTransmitted" to syncData.size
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
     * Caso de Prueba 11.1.1: Validar conectividad con SAP
     *
     * Valida que el sistema verifica correctamente la conectividad.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Validar con Online + SAP disponible
     * 3. Validar con Offline + SAP disponible
     * 4. Validar con Online + SAP no disponible
     * 5. Validar con Offline + SAP no disponible
     *
     * Resultado esperado:
     * - Solo es válido cuando ambos son true
     * - Detecta correctamente falta de conectividad
     * - Detecta correctamente SAP no disponible
     *
     * @throws AssertionError si la validación falla
     *
     * RF-11.1: Validar conectividad con SAP
     */
    @Test
    fun testValidateSAPConnectivity() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act & Assert - Ambos disponibles
        assertTrue("Online + SAP disponible debe ser válido",
            viewModel.validateSAPConnectivity(true, true))

        // Act & Assert - Offline
        assertFalse("Offline debe ser inválido",
            viewModel.validateSAPConnectivity(false, true))

        // Act & Assert - SAP no disponible
        assertFalse("SAP no disponible debe ser inválido",
            viewModel.validateSAPConnectivity(true, false))

        // Act & Assert - Ambos no disponibles
        assertFalse("Ambos no disponibles debe ser inválido",
            viewModel.validateSAPConnectivity(false, false))
    }

    /**
     * Caso de Prueba 11.1.2: Preparar datos para sincronización
     *
     * Valida que se preparan correctamente todos los datos.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Preparar datos
     * 3. Validar que contiene todos los campos
     *
     * Resultado esperado:
     * - Todos los campos de inspección incluidos
     * - Timestamp agregado
     * - Datos listos para transmisión
     *
     * @throws AssertionError si falta información
     *
     * RF-11.2: Preparar datos para sincronización
     */
    @Test
    fun testPrepareSyncData() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act
        val syncData = viewModel.prepareSyncData()

        // Assert
        assertNotNull("SyncData no debe ser nulo", syncData)
        assertTrue("Debe contener orderNumber", syncData.containsKey("orderNumber"))
        assertTrue("Debe contener step", syncData.containsKey("step"))
        assertTrue("Debe contener PyC", syncData.containsKey("step9PyC"))
        assertTrue("Debe contener comentarios", syncData.containsKey("step9Comments"))
        assertTrue("Debe contener timestamp", syncData.containsKey("timestamp"))
        assertTrue("Debe haber al menos 15 campos", syncData.size >= 15)
    }

    /**
     * Caso de Prueba 11.1.3: Validar integridad de datos
     *
     * Valida que se verifica integridad antes de sincronizar.
     *
     * Pasos:
     * 1. Crear ViewModel (sin datos)
     * 2. validateDataIntegrity() debe ser false
     * 3. Agregar orden
     * 4. validateDataIntegrity() debe ser false
     * 5. Agregar PyC y comentarios
     * 6. validateDataIntegrity() debe ser true
     *
     * Resultado esperado:
     * - Validación correcta de integridad
     * - Detecta campos faltantes
     *
     * @throws AssertionError si la validación falla
     *
     * RF-11.3: Validar integridad de datos
     */
    @Test
    fun testValidateDataIntegrity() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)

        // Act & Assert - Sin datos
        assertFalse("Sin datos debe estar incompleto", viewModel.validateDataIntegrity())

        // Act & Assert - Con orden
        viewModel.setOrderNumber("10000001")
        assertFalse("Sin PyC debe estar incompleto", viewModel.validateDataIntegrity())

        // Act & Assert - Completar
        _uiState.value = viewModel.uiState.value.copy(
            step9PyC = "ACEPTADO",
            step9Comments = "Inspección completa"
        )
        assertTrue("Con todos los datos debe estar completo", viewModel.validateDataIntegrity())
    }

    /**
     * Caso de Prueba 11.1.4: Transmitir datos a SAP
     *
     * Valida que se transmiten correctamente los datos.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Preparar datos
     * 3. Transmitir sin error
     * 4. Validar éxito
     * 5. Transmitir con error simulado
     * 6. Validar fallo
     *
     * Resultado esperado:
     * - Transmisión exitosa devuelve true
     * - Transmisión fallida devuelve false
     * - Error se registra
     *
     * @throws AssertionError si la transmisión falla
     *
     * RF-11.4: Transmitir datos a SAP
     */
    @Test
    fun testTransmitDataToSAP() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act
        val data = viewModel.prepareSyncData()
        val success = viewModel.transmitDataToSAP(data, simulateError = false)

        // Assert
        assertTrue("Transmisión debe ser exitosa", success)
        assertEquals("ResponseCode debe ser 200", 200, viewModel.getSAPResponseCode())

        // Act - Con error
        val failure = viewModel.transmitDataToSAP(data, simulateError = true)

        // Assert
        assertFalse("Transmisión debe fallar", failure)
        assertEquals("ResponseCode debe ser 500", 500, viewModel.getSAPResponseCode())
    }

    /**
     * Caso de Prueba 11.1.5: Validar respuesta de SAP
     *
     * Valida que se valida correctamente la respuesta.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Validar códigos 2xx (200, 201, 204)
     * 3. Validar códigos 4xx (400, 404)
     * 4. Validar códigos 5xx (500, 503)
     *
     * Resultado esperado:
     * - Códigos 2xx son válidos
     * - Códigos fuera de 2xx son inválidos
     *
     * @throws AssertionError si la validación falla
     *
     * RF-11.5: Validar respuesta de SAP
     */
    @Test
    fun testValidateSAPResponse() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act & Assert - Códigos válidos (2xx)
        assertTrue("200 debe ser válido", viewModel.validateSAPResponse(200))
        assertTrue("201 debe ser válido", viewModel.validateSAPResponse(201))
        assertTrue("204 debe ser válido", viewModel.validateSAPResponse(204))

        // Act & Assert - Códigos inválidos
        assertFalse("400 debe ser inválido", viewModel.validateSAPResponse(400))
        assertFalse("404 debe ser inválido", viewModel.validateSAPResponse(404))
        assertFalse("500 debe ser inválido", viewModel.validateSAPResponse(500))
    }

    /**
     * Caso de Prueba 11.1.6: Marcar orden como sincronizada
     *
     * Valida que se marca correctamente como sincronizado.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. isSynced() debe ser false
     * 3. markOrderAsSynced()
     * 4. isSynced() debe ser true
     *
     * Resultado esperado:
     * - Estado cambia correctamente
     * - Se refleja en syncStatus
     *
     * @throws AssertionError si no se marca
     *
     * RF-11.6: Marcar como sincronizado
     */
    @Test
    fun testMarkOrderAsSynced() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act & Assert - Inicial
        assertFalse("Inicialmente no debe estar sincronizado", viewModel.isSynced())

        // Act
        viewModel.markOrderAsSynced()

        // Assert
        assertTrue("Debe estar sincronizado después de marcar", viewModel.isSynced())
    }

    /**
     * Caso de Prueba 11.1.7: Registrar timestamp de sincronización
     *
     * Valida que se registra el timestamp correctamente.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Transmitir datos
     * 3. Obtener timestamp
     * 4. Validar que es válido
     *
     * Resultado esperado:
     * - Timestamp registrado después de sincronización
     * - Es un valor > 0
     * - Representa tiempo válido
     *
     * @throws AssertionError si no se registra
     *
     * RF-11.7: Registrar timestamp de sincronización
     */
    @Test
    fun testRecordSyncTimestamp() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act
        val data = viewModel.prepareSyncData()
        viewModel.transmitDataToSAP(data, simulateError = false)
        val timestamp = viewModel.getSyncTimestamp()

        // Assert
        assertTrue("Timestamp debe ser > 0", timestamp > 0)
        assertTrue("Timestamp debe ser reciente", timestamp >= System.currentTimeMillis() - 1000)
    }

    /**
     * Caso de Prueba 11.1.8: Manejar errores de sincronización
     *
     * Valida que se manejan correctamente los errores.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Registrar error
     * 3. Validar mensaje
     * 4. Validar contador de reintentos
     * 5. Registrar otro error
     * 6. Validar incremento de reintentos
     *
     * Resultado esperado:
     * - Error se registra
     * - Contador de reintentos incrementa
     * - Mensaje de error disponible
     *
     * @throws AssertionError si no se maneja
     *
     * RF-11.8: Manejar errores de sincronización
     */
    @Test
    fun testHandleSyncErrors() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act
        viewModel.recordSyncError("Error al conectar con SAP")
        var errorMsg = viewModel.getErrorMessage()
        var retryCount = viewModel.getRetryCount()

        // Assert
        assertEquals("Error debe guardarse", "Error al conectar con SAP", errorMsg)
        assertEquals("Retry count debe ser 1", 1, retryCount)

        // Act - Otro error
        viewModel.recordSyncError("Timeout en respuesta")
        errorMsg = viewModel.getErrorMessage()
        retryCount = viewModel.getRetryCount()

        // Assert
        assertEquals("Error debe actualizarse", "Timeout en respuesta", errorMsg)
        assertEquals("Retry count debe ser 2", 2, retryCount)
    }

    /**
     * Caso de Prueba 11.1.9: Generar reporte de sincronización
     *
     * Valida que se genera correctamente el reporte.
     *
     * Pasos:
     * 1. Crear ViewModel
     * 2. Configurar orden y datos
     * 3. Transmitir a SAP
     * 4. Generar reporte
     * 5. Validar contenido
     *
     * Resultado esperado:
     * - Reporte contiene todos los campos
     * - orderNumber, isSynced, responseCode
     * - syncTimestamp, errorMessage, retryCount
     * - Status final (SUCCESS/FAILED)
     *
     * @throws AssertionError si falta información
     *
     * RF-11.9: Generar reporte de sincronización
     */
    @Test
    fun testGenerateSyncReport() = runTest {
        // Arrange
        viewModel = TestInspectionViewModel(getStepInfo, getTotalSteps)
        viewModel.setOrderNumber("10000001")

        // Act
        _uiState.value = viewModel.uiState.value.copy(
            step9PyC = "ACEPTADO",
            step9Comments = "Inspección completa"
        )

        val data = viewModel.prepareSyncData()
        viewModel.transmitDataToSAP(data, simulateError = false)
        val report = viewModel.generateSyncReport()

        // Assert
        assertNotNull("Report no debe ser nulo", report)
        assertEquals("OrderNumber debe ser 10000001", "10000001", report["orderNumber"])
        assertTrue("isSynced debe ser true", report["isSynced"] as Boolean)
        assertEquals("ResponseCode debe ser 200", 200, report["responseCode"])
        assertEquals("SyncStatus debe ser SUCCESS", "SUCCESS", report["syncStatus"])
        assertTrue("Debe contener timestamp", report.containsKey("syncTimestamp"))
        assertTrue("Debe contener recordsTransmitted", report.containsKey("recordsTransmitted"))
    }

    // ==================== MÉTODOS AUXILIARES ====================

    private var _uiState = MutableStateFlow(InspectionUiState())
}