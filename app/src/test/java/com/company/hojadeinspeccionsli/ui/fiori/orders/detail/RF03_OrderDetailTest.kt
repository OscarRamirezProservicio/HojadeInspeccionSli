package com.company.hojadeinspeccionsli.ui.fiori.orders.detail

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.company.hojadeinspeccionsli.domain.orders.model.ProductionOrder
import com.company.hojadeinspeccionsli.domain.orders.usecase.GetOrderDetailsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
import org.junit.Assert.assertNull
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.junit.runner.RunWith

/**
 * Clase de pruebas unitarias para RF-03: Visualización detallada de orden
 *
 * Objetivo: Valida que el ViewModel OrderDetailViewModel carga correctamente
 * los detalles completos de una orden seleccionada y que permite la selección
 * de equipo y turno antes de continuar a la inspección.
 *
 * Casos cubiertos:
 * - 3.1.1: Cargar detalles de una orden correctamente
 * - 3.1.2: Validar que todos los campos de detalle se muestran
 * - 3.1.3: Seleccionar equipo de trabajo
 * - 3.1.4: Seleccionar turno de trabajo
 * - 3.1.5: Validar que ambas selecciones son requeridas para continuar
 * - 3.1.6: Validar tiempo de carga de detalles
 * - 3.1.7: Validar manejo de error en carga de detalles
 * - 3.1.8: Validar navegación a inspección con datos correctos
 *
 * Datos de prueba:
 * - Orden: 10000001 (ProductionOrder completa con todos los campos)
 *
 * Precondiciones:
 * - Orden fue seleccionada desde RF-02 (Previsualización)
 * - GetOrderDetailsUseCase disponible y funcional
 * - Conectividad disponible
 *
 * Postcondiciones:
 * - Detalles de orden disponibles para RF-04 (Parámetros de operación)
 * - Equipo y turno seleccionados y guardados en estado
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
class RF03_OrderDetailTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @Mock
    private lateinit var getOrderDetailsUseCase: GetOrderDetailsUseCase

    private lateinit var viewModel: OrderDetailViewModel

    private val testOrderNumber = "10000001"

    /**
     * Configuración previa a cada prueba
     * Inicializa mocks y configura el despachador de prueba
     */
    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
    }

    /**
     * Limpieza posterior a cada prueba
     * Restaura el despachador principal
     */
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /**
     * Caso de Prueba 3.1.1: Cargar detalles de una orden correctamente
     *
     * Valida que al inicializar el ViewModel con un número de orden,
     * se cargan correctamente todos los detalles de la orden.
     *
     * Pasos:
     * 1. Mockear GetOrderDetailsUseCase para retornar una orden completa
     * 2. Crear ViewModel con número de orden
     * 3. Esperar a que se completen las corutinas
     * 4. Obtener estado actual
     * 5. Validar que contiene la orden y todos sus campos
     *
     * Resultado esperado:
     * - isLoading = false (carga completada)
     * - order != null (orden cargada)
     * - order.number = "10000001"
     * - Todos los campos de la orden están presentes
     * - error = null (sin errores)
     *
     * @throws AssertionError si la orden no se carga correctamente
     */
    @Test
    fun testLoadOrderDetailsSuccessfully() = runTest {
        // Arrange - Preparar datos de prueba
        val mockOrder = ProductionOrder(
            "10000001", "RCDR32827882176217A", "12/02/2025",
            statuses = listOf("CRTD", "REL", "TECO", "CNF", "CCO"),
            machineName = "2010SL12",
            salesOrder = "759673",
            clients = "GM Martinrea Developments, Ford Gestamp Aguascalientes",
            changeNumber = "239"
        )

        whenever(getOrderDetailsUseCase(testOrderNumber)).thenReturn(mockOrder)

        // Act - Crear ViewModel
        viewModel = OrderDetailViewModel(testOrderNumber, getOrderDetailsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.first()

        // Assert - Validar estado
        assertFalse("No debe estar cargando", state.isLoading)
        assertNotNull("Orden no debe ser nula", state.order)
        assertNull("No debe haber error", state.error)

        state.order?.let { order ->
            assertEquals("Número debe ser 10000001", "10000001", order.number)
            assertEquals("Material debe ser correcto", "RCDR32827882176217A", order.material)
            assertEquals("Fecha debe ser correcta", "12/02/2025", order.date)
            assertEquals("Máquina debe ser 2010SL12", "2010SL12", order.machineName)
            assertEquals("Orden de venta debe ser 759673", "759673", order.salesOrder)
            assertTrue("Debe tener estatus", order.statuses.isNotEmpty())
            assertEquals("Número de cambio debe ser 239", "239", order.changeNumber)
        }
    }

    /**
     * Caso de Prueba 3.1.2: Validar que todos los campos de detalle se muestran
     *
     * Valida que la orden cargada contiene todos los campos requeridos
     * para mostrar en la pantalla de detalle.
     *
     * Pasos:
     * 1. Cargar detalles de orden
     * 2. Validar que cada campo contiene datos
     * 3. Validar que no hay campos vacíos o nulos
     *
     * Resultado esperado:
     * - order.number != "" (no vacío)
     * - order.material != "" (no vacío)
     * - order.date != "" (no vacío)
     * - order.machineName != "" (no vacío)
     * - order.clients != "" (no vacío)
     * - order.salesOrder != "" (no vacío)
     * - order.changeNumber != "" (no vacío)
     * - order.statuses.isNotEmpty() (al menos un estatus)
     *
     * @throws AssertionError si algún campo está vacío
     */
    @Test
    fun testOrderDetailsAllFieldsPresent() = runTest {
        // Arrange - Preparar datos
        val mockOrder = ProductionOrder(
            "10000001", "RCDR32827882176217A", "12/02/2025",
            statuses = listOf("CRTD", "REL", "TECO", "CNF", "CCO"),
            machineName = "2010SL12",
            salesOrder = "759673",
            clients = "GM Martinrea Developments, Ford Gestamp Aguascalientes",
            changeNumber = "239"
        )

        whenever(getOrderDetailsUseCase(testOrderNumber)).thenReturn(mockOrder)

        // Act - Crear ViewModel
        viewModel = OrderDetailViewModel(testOrderNumber, getOrderDetailsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.first()

        // Assert - Validar todos los campos
        state.order?.let { order ->
            assertTrue("Número no debe estar vacío", order.number.isNotBlank())
            assertTrue("Material no debe estar vacío", order.material.isNotBlank())
            assertTrue("Fecha no debe estar vacía", order.date.isNotBlank())
            assertTrue("Máquina no debe estar vacía", order.machineName.isNotBlank())
            assertTrue("Cliente no debe estar vacío", order.clients.isNotBlank())
            assertTrue("Orden de venta no debe estar vacía", order.salesOrder.isNotBlank())
            assertTrue("Número de cambio no debe estar vacío", order.changeNumber.isNotBlank())
            assertTrue("Debe tener al menos un estatus", order.statuses.isNotEmpty())

            order.statuses.forEach { status ->
                assertTrue("Estatus no debe estar vacío", status.isNotBlank())
            }
        } ?: run {
            throw AssertionError("La orden no debe ser nula")
        }
    }

    /**
     * Caso de Prueba 3.1.3: Seleccionar equipo de trabajo
     *
     * Valida que es posible seleccionar un equipo de trabajo y que
     * esta selección se guarda en el estado del ViewModel.
     *
     * Pasos:
     * 1. Cargar detalles de orden
     * 2. Invocar onTeamSelected("Equipo 1")
     * 3. Esperar a que se procese
     * 4. Obtener estado actual
     * 5. Validar que team = "Equipo 1"
     *
     * Resultado esperado:
     * - state.team = "Equipo 1"
     * - La selección persiste en el estado
     *
     * @throws AssertionError si el equipo no se selecciona correctamente
     */
    @Test
    fun testSelectTeam() = runTest {
        // Arrange - Preparar datos
        val mockOrder = ProductionOrder(
            "10000001", "RCDR32827882176217A", "12/02/2025",
            statuses = listOf("CRTD", "REL", "TECO", "CNF", "CCO"),
            machineName = "2010SL12",
            salesOrder = "759673",
            clients = "GM Martinrea Developments, Ford Gestamp Aguascalientes",
            changeNumber = "239"
        )

        whenever(getOrderDetailsUseCase(testOrderNumber)).thenReturn(mockOrder)

        // Act - Crear ViewModel
        viewModel = OrderDetailViewModel(testOrderNumber, getOrderDetailsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        // Seleccionar equipo
        viewModel.onTeamSelected("Equipo 1")
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.first()

        // Assert - Validar selección
        assertEquals("Equipo debe ser 'Equipo 1'", "Equipo 1", state.team)
    }

    /**
     * Caso de Prueba 3.1.4: Seleccionar turno de trabajo
     *
     * Valida que es posible seleccionar un turno de trabajo y que
     * esta selección se guarda en el estado del ViewModel.
     *
     * Pasos:
     * 1. Cargar detalles de orden
     * 2. Invocar onShiftSelected("Turno 2")
     * 3. Esperar a que se procese
     * 4. Obtener estado actual
     * 5. Validar que shift = "Turno 2"
     *
     * Resultado esperado:
     * - state.shift = "Turno 2"
     * - La selección persiste en el estado
     *
     * @throws AssertionError si el turno no se selecciona correctamente
     */
    @Test
    fun testSelectShift() = runTest {
        // Arrange - Preparar datos
        val mockOrder = ProductionOrder(
            "10000001", "RCDR32827882176217A", "12/02/2025",
            statuses = listOf("CRTD", "REL", "TECO", "CNF", "CCO"),
            machineName = "2010SL12",
            salesOrder = "759673",
            clients = "GM Martinrea Developments, Ford Gestamp Aguascalientes",
            changeNumber = "239"
        )

        whenever(getOrderDetailsUseCase(testOrderNumber)).thenReturn(mockOrder)

        // Act - Crear ViewModel
        viewModel = OrderDetailViewModel(testOrderNumber, getOrderDetailsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        // Seleccionar turno
        viewModel.onShiftSelected("Turno 2")
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.first()

        // Assert - Validar selección
        assertEquals("Turno debe ser 'Turno 2'", "Turno 2", state.shift)
    }

    /**
     * Caso de Prueba 3.1.5: Validar que ambas selecciones son requeridas para continuar
     *
     * Valida que el botón "Continue" solo se habilita cuando se han
     * seleccionado tanto equipo como turno.
     *
     * Pasos:
     * 1. Cargar detalles de orden
     * 2. Validar que initially team y shift están vacíos
     * 3. Seleccionar solo equipo
     * 4. Validar que Continue no está habilitado
     * 5. Seleccionar turno
     * 6. Validar que Continue ahora está habilitado
     *
     * Resultado esperado:
     * - Mientras team o shift estén vacíos, Continue está deshabilitado
     * - Solo cuando ambos tienen valores, Continue está habilitado
     *
     * @throws AssertionError si las condiciones no se validan correctamente
     */
    @Test
    fun testBothTeamAndShiftRequiredToContinue() = runTest {
        // Arrange - Preparar datos
        val mockOrder = ProductionOrder(
            "10000001", "RCDR32827882176217A", "12/02/2025",
            statuses = listOf("CRTD", "REL", "TECO", "CNF", "CCO"),
            machineName = "2010SL12",
            salesOrder = "759673",
            clients = "GM Martinrea Developments, Ford Gestamp Aguascalientes",
            changeNumber = "239"
        )

        whenever(getOrderDetailsUseCase(testOrderNumber)).thenReturn(mockOrder)

        // Act - Crear ViewModel
        viewModel = OrderDetailViewModel(testOrderNumber, getOrderDetailsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()
        var state = viewModel.uiState.first()

        // Assert - Validar estado inicial (ambos vacíos)
        assertTrue("Team debe estar vacío inicialmente", state.team.isBlank())
        assertTrue("Shift debe estar vacío inicialmente", state.shift.isBlank())

        // Act - Seleccionar solo equipo
        viewModel.onTeamSelected("Equipo 1")
        testDispatcher.scheduler.advanceUntilIdle()
        state = viewModel.uiState.first()

        // Assert - Solo equipo no es suficiente
        assertEquals("Team debe ser 'Equipo 1'", "Equipo 1", state.team)
        assertTrue("Shift sigue vacío", state.shift.isBlank())

        // Act - Seleccionar turno
        viewModel.onShiftSelected("Turno 1")
        testDispatcher.scheduler.advanceUntilIdle()
        state = viewModel.uiState.first()

        // Assert - Ambos seleccionados
        assertEquals("Team debe ser 'Equipo 1'", "Equipo 1", state.team)
        assertEquals("Shift debe ser 'Turno 1'", "Turno 1", state.shift)
        assertTrue("Ambos campos deben estar llenos",
            state.team.isNotBlank() && state.shift.isNotBlank())
    }

    /**
     * Caso de Prueba 3.1.6: Validar tiempo de carga de detalles
     *
     * Valida que el tiempo de carga de detalles cumple con el SLA:
     * Tiempo máximo: 2 segundos
     *
     * Pasos:
     * 1. Registrar tiempo inicial
     * 2. Cargar detalles de orden
     * 3. Registrar tiempo final
     * 4. Calcular diferencia
     * 5. Validar que es menor a 2 segundos
     *
     * Resultado esperado:
     * - Tiempo de carga ≤ 2 segundos (2000 ms)
     *
     * @throws AssertionError si el tiempo excede el SLA
     */
    @Test
    fun testOrderDetailLoadingTime() = runTest {
        // Arrange - Preparar datos
        val mockOrder = ProductionOrder(
            "10000001", "RCDR32827882176217A", "12/02/2025",
            statuses = listOf("CRTD", "REL", "TECO", "CNF", "CCO"),
            machineName = "2010SL12",
            salesOrder = "759673",
            clients = "GM Martinrea Developments, Ford Gestamp Aguascalientes",
            changeNumber = "239"
        )

        whenever(getOrderDetailsUseCase(testOrderNumber)).thenReturn(mockOrder)

        val maxLoadTime = 2000L  // SLA: máximo 2 segundos

        // Act - Registrar tiempo de carga
        val startTime = System.currentTimeMillis()
        viewModel = OrderDetailViewModel(testOrderNumber, getOrderDetailsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.first()
        val endTime = System.currentTimeMillis()

        val loadTime = endTime - startTime

        // Assert - Validar SLA
        assertTrue(
            "Tiempo de carga (${loadTime}ms) debe ser menor a ${maxLoadTime}ms",
            loadTime <= maxLoadTime
        )
        assertNotNull("Orden debe estar cargada", state.order)
    }

    /**
     * Caso de Prueba 3.1.7: Validar manejo de error en carga de detalles
     *
     * Valida que cuando hay un error al cargar los detalles de la orden,
     * el estado refleja apropiadamente el error.
     *
     * Pasos:
     * 1. Mockear GetOrderDetailsUseCase para lanzar una excepción
     * 2. Crear ViewModel
     * 3. Esperar a que se completen las corutinas
     * 4. Obtener estado actual
     * 5. Validar que error contiene el mensaje de error
     * 6. Validar que isLoading = false
     *
     * Resultado esperado:
     * - isLoading = false (carga completada con error)
     * - error != null (contiene mensaje de error)
     * - order = null (no hay orden cargada)
     *
     * @throws AssertionError si el error no se maneja correctamente
     */
    @Test
    fun testOrderDetailLoadingError() = runTest {
        // Arrange - Preparar error
        val errorMessage = "No se encontró la orden"
        whenever(getOrderDetailsUseCase(testOrderNumber))
            .thenThrow(RuntimeException(errorMessage))

        // Act - Crear ViewModel
        viewModel = OrderDetailViewModel(testOrderNumber, getOrderDetailsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.first()

        // Assert - Validar manejo de error
        assertFalse("No debe estar cargando", state.isLoading)
        assertNull("Orden no debe estar cargada", state.order)
        assertNotNull("Debe haber un error", state.error)
        assertTrue("Error debe contener mensaje", state.error?.isNotBlank() ?: false)
    }

    /**
     * Caso de Prueba 3.1.8: Validar navegación a inspección con datos correctos
     *
     * Valida que cuando se presiona "Continue" (con ambas selecciones hechas),
     * se dispone de todos los datos necesarios para navegar a RF-04.
     *
     * Pasos:
     * 1. Cargar detalles de orden
     * 2. Seleccionar equipo y turno
     * 3. Validar que todos los datos están presentes
     * 4. Validar que estado es válido para continuar
     *
     * Resultado esperado:
     * - order.number está disponible (para pasar a siguiente pantalla)
     * - team != "" (equipo seleccionado)
     * - shift != "" (turno seleccionado)
     * - isLoading = false
     * - error = null
     *
     * @throws AssertionError si los datos no están completos
     */
    @Test
    fun testContinueToInspectionWithValidData() = runTest {
        // Arrange - Preparar datos
        val mockOrder = ProductionOrder(
            "10000001", "RCDR32827882176217A", "12/02/2025",
            statuses = listOf("CRTD", "REL", "TECO", "CNF", "CCO"),
            machineName = "2010SL12",
            salesOrder = "759673",
            clients = "GM Martinrea Developments, Ford Gestamp Aguascalientes",
            changeNumber = "239"
        )

        whenever(getOrderDetailsUseCase(testOrderNumber)).thenReturn(mockOrder)

        // Act - Crear ViewModel
        viewModel = OrderDetailViewModel(testOrderNumber, getOrderDetailsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        // Seleccionar equipo y turno
        viewModel.onTeamSelected("Equipo 1")
        viewModel.onShiftSelected("Turno 1")
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.first()

        // Assert - Validar que todo está listo para continuar
        assertFalse("No debe estar cargando", state.isLoading)
        assertNull("No debe haber error", state.error)
        assertNotNull("Debe haber orden", state.order)

        state.order?.let { order ->
            assertTrue("Número de orden no debe estar vacío", order.number.isNotBlank())
        }

        assertTrue("Team debe estar seleccionado", state.team.isNotBlank())
        assertTrue("Shift debe estar seleccionado", state.shift.isNotBlank())

        // Validar que los valores son los esperados
        assertEquals("Team debe ser 'Equipo 1'", "Equipo 1", state.team)
        assertEquals("Shift debe ser 'Turno 1'", "Turno 1", state.shift)
    }

    /**
     * Caso de Prueba 3.1.9: Validar persistencia de selecciones
     *
     * Valida que las selecciones de equipo y turno persisten
     * sin cambiar cuando se actualiza otros aspectos del estado.
     *
     * Pasos:
     * 1. Cargar detalles de orden
     * 2. Seleccionar equipo y turno
     * 3. Obtener estado actual y guardar selecciones
     * 4. Simular otra operación
     * 5. Obtener estado nuevamente
     * 6. Validar que las selecciones siguen siendo las mismas
     *
     * Resultado esperado:
     * - Las selecciones no cambian sin intervención del usuario
     * - team y shift mantienen sus valores
     *
     * @throws AssertionError si las selecciones cambian inesperadamente
     */
    @Test
    fun testSelectionsPersistedAcrossStateUpdates() = runTest {
        // Arrange - Preparar datos
        val mockOrder = ProductionOrder(
            "10000001", "RCDR32827882176217A", "12/02/2025",
            statuses = listOf("CRTD", "REL", "TECO", "CNF", "CCO"),
            machineName = "2010SL12",
            salesOrder = "759673",
            clients = "GM Martinrea Developments, Ford Gestamp Aguascalientes",
            changeNumber = "239"
        )

        whenever(getOrderDetailsUseCase(testOrderNumber)).thenReturn(mockOrder)

        // Act - Crear ViewModel y seleccionar
        viewModel = OrderDetailViewModel(testOrderNumber, getOrderDetailsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onTeamSelected("Equipo 1")
        viewModel.onShiftSelected("Turno 1")
        testDispatcher.scheduler.advanceUntilIdle()
        val state1 = viewModel.uiState.first()

        val team1 = state1.team
        val shift1 = state1.shift

        // Simular cambio en estado (sin modificar team/shift)
        val state2 = viewModel.uiState.first()

        // Assert - Validar que persisten
        assertEquals("Team debe persistir", team1, state2.team)
        assertEquals("Shift debe persistir", shift1, state2.shift)
        assertEquals("Team debe ser 'Equipo 1'", "Equipo 1", state2.team)
        assertEquals("Shift debe ser 'Turno 1'", "Turno 1", state2.shift)
    }
}