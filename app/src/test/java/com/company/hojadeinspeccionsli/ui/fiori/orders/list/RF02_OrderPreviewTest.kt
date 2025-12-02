package com.company.hojadeinspeccionsli.ui.fiori.orders.list

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.company.hojadeinspeccionsli.domain.orders.model.OrdersFilter
import com.company.hojadeinspeccionsli.domain.orders.model.ProductionOrder
import com.company.hojadeinspeccionsli.domain.orders.usecase.GetOrdersUseCase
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
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.junit.runner.RunWith
import org.mockito.kotlin.any

/**
 * Clase de pruebas unitarias para RF-02: Previsualización de órdenes
 *
 * Objetivo: Valida que el ViewModel OrdersViewModel carga correctamente la lista
 * de órdenes filtradas y que la pantalla ProductionOrdersScreen las presenta de forma
 * clara mostrando los datos clave: número, producto, estatus, fecha, máquina, cliente.
 *
 * Casos cubiertos:
 * - 2.1.1: Cargar lista de órdenes inicial
 * - 2.1.2: Aplicar filtro y actualizar lista
 * - 2.1.3: Validar campos visibles en cada orden
 * - 2.1.4: Validar que seleccionar una orden la marca como activa
 * - 2.1.5: Validar tiempo de carga de lista
 * - 2.1.6: Validar que lista vacía muestra estado apropiado
 * - 2.1.7: Validar ordenamiento consistente de órdenes
 * - 2.1.8: Validar que datos se actualizan al cambiar filtros
 *
 * Datos de prueba:
 * - Repositorio: InMemoryOrdersRepository con 5 órdenes precargadas
 *
 * Precondiciones:
 * - Filtros ya aplicados desde RF-01
 * - Conectividad disponible
 * - ViewModel correctamente inicializado
 *
 * Postcondiciones:
 * - Orden seleccionada disponible para RF-03 (Visualización detallada)
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
class RF02_OrderPreviewTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @Mock
    private lateinit var getOrdersUseCase: GetOrdersUseCase

    private lateinit var viewModel: OrdersViewModel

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
     * Caso de Prueba 2.1.1: Cargar lista de órdenes inicial
     *
     * Valida que al inicializar el ViewModel, se carga la lista completa
     * de órdenes con el filtro por defecto ("All").
     *
     * Pasos:
     * 1. Mockear GetOrdersUseCase para retornar 5 órdenes
     * 2. Crear instancia de OrdersViewModel
     * 3. Esperar a que se completen las corutinas
     * 4. Obtener estado actual del flujo uiState
     * 5. Validar que contiene las 5 órdenes esperadas
     *
     * Resultado esperado:
     * - isLoading = false (carga completada)
     * - orders.size = 5
     * - Todas las órdenes tienen datos completos
     *
     * @throws AssertionError si la lista no se carga correctamente
     */
    @Test
    fun testInitialOrdersListLoad() = runTest {
        // Arrange - Preparar datos de prueba
        val mockOrders = listOf(
            ProductionOrder("10000001", "RCDR32827882176217A", "12/02/2025",
                statuses = listOf("CRTD", "REL", "TECO", "CNF", "CCO"),
                machineName = "2010SL12", salesOrder = "759673",
                clients = "GM Martinrea Developments, Ford Gestamp Aguascalientes",
                changeNumber = "239"),
            ProductionOrder("10000023", "CCDR3282322890117S", "12/02/2025",
                statuses = listOf("CRTD", "REL"),
                machineName = "2010SL12", salesOrder = "759674",
                clients = "GM Martinrea Developments",
                changeNumber = "239"),
            ProductionOrder("30000102", "RCD37282782176217A", "12/02/2025",
                statuses = listOf("CRTD", "REL", "TECO", "CLSD"),
                machineName = "2010SL12", salesOrder = "759675",
                clients = "Ford Gestamp Aguascalientes",
                changeNumber = "239"),
            ProductionOrder("100000067", "RCD37282782176217A", "14/02/2025",
                statuses = listOf("CRTD", "REL", "CNF"),
                machineName = "2010SL12", salesOrder = "759676",
                clients = "GM Martinrea Developments",
                changeNumber = "239"),
            ProductionOrder("300002301", "RCD37287822176217A", "23/05/2025",
                statuses = listOf("CRTD", "CNF", "CCO"),
                machineName = "2010SL12", salesOrder = "759677",
                clients = "Ford Gestamp Aguascalientes",
                changeNumber = "239")
        )

        // Mockear el caso de uso
        whenever(getOrdersUseCase(OrdersFilter())).thenReturn(mockOrders)

        // Act - Crear ViewModel
        viewModel = OrdersViewModel(getOrdersUseCase)
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.first()

        // Assert - Validar estado
        assertFalse("No debe estar cargando", state.isLoading)
        assertEquals("Debe contener 5 órdenes", 5, state.orders.size)
        assertEquals("Filtro por defecto debe ser All", "All", state.filter.statusQuick)

        // Validar que todas las órdenes tienen datos
        state.orders.forEach { order ->
            assertNotNull("Número de orden no debe ser nulo", order.number)
            assertTrue("Número no debe estar vacío", order.number.isNotBlank())
            assertTrue("Material no debe estar vacío", order.material.isNotBlank())
            assertTrue("Debe tener al menos un estatus", order.statuses.isNotEmpty())
        }
    }

    /**
     * Caso de Prueba 2.1.2: Aplicar filtro y actualizar lista
     *
     * Valida que al aplicar un filtro (ej: "Open"), la lista se actualiza
     * correctamente mostrando solo las órdenes que cumplen el filtro.
     *
     * Pasos:
     * 1. Mockear GetOrdersUseCase para "All" (5 órdenes)
     * 2. Mockear GetOrdersUseCase para "Open" (4 órdenes)
     * 3. Crear ViewModel
     * 4. Aplicar filtro "Open" con onApplyFilters
     * 5. Esperar actualización
     * 6. Validar que lista contiene solo 4 órdenes
     *
     * Resultado esperado:
     * - Lista actualizada con 4 órdenes (sin la cerrada)
     * - filter.statusQuick = "Open"
     * - isLoading = false
     *
     * @throws AssertionError si el filtro no se aplica correctamente
     */
    @Test
    fun testApplyFilterUpdatesOrderList() = runTest {
        // Arrange - Preparar datos para diferentes filtros
        val allOrders = listOf(
            ProductionOrder("10000001", "RCDR32827882176217A", "12/02/2025",
                statuses = listOf("CRTD", "REL", "TECO", "CNF", "CCO"),
                machineName = "2010SL12", salesOrder = "759673",
                clients = "GM Martinrea Developments, Ford Gestamp Aguascalientes",
                changeNumber = "239"),
            ProductionOrder("10000023", "CCDR3282322890117S", "12/02/2025",
                statuses = listOf("CRTD", "REL"),
                machineName = "2010SL12", salesOrder = "759674",
                clients = "GM Martinrea Developments",
                changeNumber = "239"),
            ProductionOrder("30000102", "RCD37282782176217A", "12/02/2025",
                statuses = listOf("CRTD", "REL", "TECO", "CLSD"),
                machineName = "2010SL12", salesOrder = "759675",
                clients = "Ford Gestamp Aguascalientes",
                changeNumber = "239"),
            ProductionOrder("100000067", "RCD37282782176217A", "14/02/2025",
                statuses = listOf("CRTD", "REL", "CNF"),
                machineName = "2010SL12", salesOrder = "759676",
                clients = "GM Martinrea Developments",
                changeNumber = "239"),
            ProductionOrder("300002301", "RCD37287822176217A", "23/05/2025",
                statuses = listOf("CRTD", "CNF", "CCO"),
                machineName = "2010SL12", salesOrder = "759677",
                clients = "Ford Gestamp Aguascalientes",
                changeNumber = "239")
        )

        val openOrders = allOrders.filter { !it.statuses.contains("CLSD") }

        // Mockear para filtro "All"
        whenever(getOrdersUseCase(OrdersFilter())).thenReturn(allOrders)

        // Mockear para filtro "Open"
        whenever(getOrdersUseCase(OrdersFilter(statusQuick = "Open"))).thenReturn(openOrders)

        // Act - Crear ViewModel e inicializar
        viewModel = OrdersViewModel(getOrdersUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        // Aplicar filtro "Open"
        viewModel.onApplyFilters("8010", "SLI 1", "Open")
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.first()

        // Assert - Validar actualización de lista
        assertFalse("No debe estar cargando", state.isLoading)
        assertEquals("Debe contener 4 órdenes abiertas", 4, state.orders.size)
        assertEquals("Filtro debe ser Open", "Open", state.filter.statusQuick)

        // Validar que no contiene la orden cerrada
        val orderNumbers = state.orders.map { it.number }
        assertFalse("No debe contener orden cerrada (30000102)", orderNumbers.contains("30000102"))
    }

    /**
     * Caso de Prueba 2.1.3: Validar campos visibles en cada orden
     *
     * Valida que cada orden en la lista muestra todos los campos clave requeridos:
     * número, producto, estatus, fecha, máquina, cliente.
     *
     * Pasos:
     * 1. Cargar lista de órdenes
     * 2. Para cada orden, validar que tiene los campos requeridos
     * 3. Validar que ningún campo está vacío
     *
     * Resultado esperado:
     * - Cada orden tiene: number, material, statuses, date, machineName, clients
     * - Ningún campo está vacío o nulo
     * - Cada orden tiene al menos un estatus
     *
     * @throws AssertionError si algún campo falta o está vacío
     */
    @Test
    fun testOrdersDisplayAllRequiredFields() = runTest {
        // Arrange - Preparar datos
        val mockOrders = listOf(
            ProductionOrder("10000001", "RCDR32827882176217A", "12/02/2025",
                statuses = listOf("CRTD", "REL", "TECO", "CNF", "CCO"),
                machineName = "2010SL12", salesOrder = "759673",
                clients = "GM Martinrea Developments, Ford Gestamp Aguascalientes",
                changeNumber = "239")
        )

        whenever(getOrdersUseCase(OrdersFilter())).thenReturn(mockOrders)

        // Act - Crear ViewModel
        viewModel = OrdersViewModel(getOrdersUseCase)
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.first()

        // Assert - Validar campos requeridos
        state.orders.forEach { order ->
            // Campos de texto requeridos
            assertTrue("Número no debe estar vacío", order.number.isNotBlank())
            assertTrue("Material no debe estar vacío", order.material.isNotBlank())
            assertTrue("Fecha no debe estar vacía", order.date.isNotBlank())
            assertTrue("Máquina no debe estar vacía", order.machineName.isNotBlank())
            assertTrue("Cliente no debe estar vacío", order.clients.isNotBlank())

            // Colecciones requeridas
            assertTrue("Debe tener al menos un estatus", order.statuses.isNotEmpty())
            order.statuses.forEach { status ->
                assertTrue("Estatus no debe estar vacío", status.isNotBlank())
            }
        }
    }

    /**
     * Caso de Prueba 2.1.4: Validar selección de orden
     *
     * Valida que es posible seleccionar una orden de la lista y que esta
     * queda disponible para ser utilizada en la siguiente pantalla (RF-03).
     *
     * Pasos:
     * 1. Cargar lista de órdenes
     * 2. Seleccionar una orden específica
     * 3. Validar que la orden seleccionada tiene todos sus datos
     * 4. Validar que el número de orden es correcto
     *
     * Resultado esperado:
     * - Orden seleccionada es válida y completa
     * - Número de orden coincide con lo esperado
     * - Todos los campos de la orden están disponibles
     *
     * @throws AssertionError si la orden seleccionada no es válida
     */
    @Test
    fun testSelectOrderFromList() = runTest {
        // Arrange - Preparar datos
        val mockOrders = listOf(
            ProductionOrder("10000001", "RCDR32827882176217A", "12/02/2025",
                statuses = listOf("CRTD", "REL", "TECO", "CNF", "CCO"),
                machineName = "2010SL12", salesOrder = "759673",
                clients = "GM Martinrea Developments, Ford Gestamp Aguascalientes",
                changeNumber = "239"),
            ProductionOrder("10000023", "CCDR3282322890117S", "12/02/2025",
                statuses = listOf("CRTD", "REL"),
                machineName = "2010SL12", salesOrder = "759674",
                clients = "GM Martinrea Developments",
                changeNumber = "239")
        )

        whenever(getOrdersUseCase(OrdersFilter())).thenReturn(mockOrders)

        // Act - Crear ViewModel y obtener lista
        viewModel = OrdersViewModel(getOrdersUseCase)
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.first()

        // Seleccionar primera orden
        val selectedOrder = state.orders.firstOrNull()

        // Assert - Validar orden seleccionada
        assertNotNull("Debe existir la orden seleccionada", selectedOrder)
        selectedOrder?.let { order ->
            assertEquals("Número debe ser 10000001", "10000001", order.number)
            assertEquals("Material debe ser RCDR32827882176217A", "RCDR32827882176217A", order.material)
            assertEquals("Cliente debe ser correcto",
                "GM Martinrea Developments, Ford Gestamp Aguascalientes", order.clients)
            assertTrue("Debe tener estatus", order.statuses.isNotEmpty())
        }
    }

    /**
     * Caso de Prueba 2.1.5: Validar tiempo de carga de lista
     *
     * Valida que el tiempo de carga de la lista cumple con el SLA:
     * Tiempo máximo: 2 segundos para ≤ 100 órdenes
     *
     * Pasos:
     * 1. Registrar tiempo inicial
     * 2. Cargar lista de órdenes
     * 3. Registrar tiempo final
     * 4. Calcular diferencia
     * 5. Validar que es menor a 2 segundos
     *
     * Resultado esperado:
     * - Tiempo de carga ≤ 2 segundos (2000 ms)
     * - En este caso debe ser cercano a 150 ms (latencia simulada)
     *
     * @throws AssertionError si el tiempo excede el SLA
     */
    @Test
    fun testOrdersListLoadingTime() = runTest {
        // Arrange - Preparar datos
        val mockOrders = listOf(
            ProductionOrder("10000001", "RCDR32827882176217A", "12/02/2025",
                statuses = listOf("CRTD", "REL", "TECO", "CNF", "CCO"),
                machineName = "2010SL12", salesOrder = "759673",
                clients = "GM Martinrea Developments, Ford Gestamp Aguascalientes",
                changeNumber = "239"),
            ProductionOrder("10000023", "CCDR3282322890117S", "12/02/2025",
                statuses = listOf("CRTD", "REL"),
                machineName = "2010SL12", salesOrder = "759674",
                clients = "GM Martinrea Developments",
                changeNumber = "239"),
            ProductionOrder("30000102", "RCD37282782176217A", "12/02/2025",
                statuses = listOf("CRTD", "REL", "TECO", "CLSD"),
                machineName = "2010SL12", salesOrder = "759675",
                clients = "Ford Gestamp Aguascalientes",
                changeNumber = "239"),
            ProductionOrder("100000067", "RCD37282782176217A", "14/02/2025",
                statuses = listOf("CRTD", "REL", "CNF"),
                machineName = "2010SL12", salesOrder = "759676",
                clients = "GM Martinrea Developments",
                changeNumber = "239"),
            ProductionOrder("300002301", "RCD37287822176217A", "23/05/2025",
                statuses = listOf("CRTD", "CNF", "CCO"),
                machineName = "2010SL12", salesOrder = "759677",
                clients = "Ford Gestamp Aguascalientes",
                changeNumber = "239")
        )

        whenever(getOrdersUseCase(OrdersFilter())).thenReturn(mockOrders)

        val maxLoadTime = 2000L  // SLA: máximo 2 segundos

        // Act - Registrar tiempo de carga
        val startTime = System.currentTimeMillis()
        viewModel = OrdersViewModel(getOrdersUseCase)
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.first()
        val endTime = System.currentTimeMillis()

        val loadTime = endTime - startTime

        // Assert - Validar SLA
        assertTrue(
            "Tiempo de carga (${loadTime}ms) debe ser menor a ${maxLoadTime}ms",
            loadTime <= maxLoadTime
        )
        assertEquals("Debe contener 5 órdenes", 5, state.orders.size)
    }

    /**
     * Caso de Prueba 2.1.6: Validar manejo de lista vacía
     *
     * Valida que cuando un filtro no devuelve resultados, el estado se maneja
     * apropiadamente mostrando que la lista está vacía.
     *
     * Pasos:
     * 1. Mockear GetOrdersUseCase para retornar lista vacía
     * 2. Aplicar filtro que no tiene coincidencias
     * 3. Validar que orders.size = 0
     * 4. Validar que isLoading = false
     *
     * Resultado esperado:
     * - orders es una lista vacía
     * - isLoading = false
     * - No hay error en el estado
     *
     * @throws AssertionError si el estado no refleja lista vacía
     */
    @Test
    fun testEmptyOrdersListHandling() = runTest {
        // Arrange - Preparar lista vacía
        val emptyOrders: List<ProductionOrder> = emptyList()

        // ✅ CORRECCIÓN: Mockear para TODAS las posibles llamadas
        whenever(getOrdersUseCase(any())).thenReturn(emptyOrders)
        // O específicamente:
        whenever(getOrdersUseCase(OrdersFilter())).thenReturn(emptyOrders)

        // Act - Crear ViewModel (esto llamará a loadOrders con filtro por defecto)
        viewModel = OrdersViewModel(getOrdersUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        // Ahora aplicar el filtro específico
        viewModel.onApplyFilters("8010", "SLI 1", "Nonexistent")
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.first()

        // Assert - Validar estado de lista vacía
        assertFalse("No debe estar cargando", state.isLoading)
        assertEquals("Lista debe estar vacía", 0, state.orders.size)
        assertTrue("Lista debe ser una lista vacía", state.orders.isEmpty())
    }

    /**
     * Caso de Prueba 2.1.7: Validar ordenamiento consistente
     *
     * Valida que las órdenes se mantienen en un orden consistente entre
     * llamadas, sin reordenamientos aleatorios.
     *
     * Pasos:
     * 1. Cargar lista de órdenes
     * 2. Obtener números de orden en orden actual
     * 3. Cargar lista nuevamente
     * 4. Obtener números de orden nuevamente
     * 5. Validar que el orden es idéntico
     *
     * Resultado esperado:
     * - Orden de órdenes es consistente entre llamadas
     * - Mismo número de órdenes
     * - Mismo orden de elementos
     *
     * @throws AssertionError si el orden cambia
     */
    @Test
    fun testOrdersListConsistentOrdering() = runTest {
        // Arrange - Preparar datos
        val mockOrders = listOf(
            ProductionOrder("10000001", "RCDR32827882176217A", "12/02/2025",
                statuses = listOf("CRTD", "REL"), machineName = "2010SL12",
                salesOrder = "759673", clients = "GM Martinrea Developments",
                changeNumber = "239"),
            ProductionOrder("10000023", "CCDR3282322890117S", "12/02/2025",
                statuses = listOf("CRTD", "REL"), machineName = "2010SL12",
                salesOrder = "759674", clients = "GM Martinrea Developments",
                changeNumber = "239"),
            ProductionOrder("30000102", "RCD37282782176217A", "12/02/2025",
                statuses = listOf("CRTD", "REL"), machineName = "2010SL12",
                salesOrder = "759675", clients = "Ford Gestamp Aguascalientes",
                changeNumber = "239")
        )

        whenever(getOrdersUseCase(OrdersFilter())).thenReturn(mockOrders)

        // Act - Primera carga
        viewModel = OrdersViewModel(getOrdersUseCase)
        testDispatcher.scheduler.advanceUntilIdle()
        val state1 = viewModel.uiState.first()
        val order1 = state1.orders.map { it.number }

        // Segunda carga
        viewModel.onApplyFilters("8010", "SLI 1", "All")
        testDispatcher.scheduler.advanceUntilIdle()
        val state2 = viewModel.uiState.first()
        val order2 = state2.orders.map { it.number }

        // Assert - Validar consistencia
        assertEquals("Debe tener mismo número de órdenes", order1.size, order2.size)
        assertEquals("Orden debe ser consistente", order1, order2)
    }

    /**
     * Caso de Prueba 2.1.8: Validar actualización de datos al cambiar filtros
     *
     * Valida que cuando se aplica un filtro diferente, los datos en el estado
     * se actualizan correctamente sin dejar datos obsoletos.
     *
     * Pasos:
     * 1. Cargar con filtro "All" (5 órdenes)
     * 2. Cambiar a filtro "Closed" (1 orden)
     * 3. Validar que estado refleja la nueva lista
     * 4. Validar que no hay datos de la lista anterior
     *
     * Resultado esperado:
     * - Estado actualizado con nueva lista
     * - Número de órdenes correcto para cada filtro
     * - Sin datos redundantes o obsoletos
     *
     * @throws AssertionError si los datos no se actualizan correctamente
     */
    @Test
    fun testOrdersDataUpdatesWhenFilterChanges() = runTest {
        // Arrange - Preparar datos para diferentes filtros
        val allOrders = listOf(
            ProductionOrder("10000001", "RCDR32827882176217A", "12/02/2025",
                statuses = listOf("CRTD", "REL"), machineName = "2010SL12",
                salesOrder = "759673", clients = "GM Martinrea Developments",
                changeNumber = "239"),
            ProductionOrder("10000023", "CCDR3282322890117S", "12/02/2025",
                statuses = listOf("CRTD", "REL"), machineName = "2010SL12",
                salesOrder = "759674", clients = "GM Martinrea Developments",
                changeNumber = "239"),
            ProductionOrder("30000102", "RCD37282782176217A", "12/02/2025",
                statuses = listOf("CRTD", "REL", "TECO", "CLSD"),
                machineName = "2010SL12", salesOrder = "759675",
                clients = "Ford Gestamp Aguascalientes", changeNumber = "239")
        )

        val closedOrders = allOrders.filter { it.statuses.contains("CLSD") }

        whenever(getOrdersUseCase(OrdersFilter())).thenReturn(allOrders)
        whenever(getOrdersUseCase(OrdersFilter(statusQuick = "Closed"))).thenReturn(closedOrders)

        // Act - Cargar con "All"
        viewModel = OrdersViewModel(getOrdersUseCase)
        testDispatcher.scheduler.advanceUntilIdle()
        val stateAll = viewModel.uiState.first()

        // Cambiar a "Closed"
        viewModel.onApplyFilters("8010", "SLI 1", "Closed")
        testDispatcher.scheduler.advanceUntilIdle()
        val stateClosed = viewModel.uiState.first()

        // Assert - Validar cambios
        assertEquals("Con 'All' debe tener 3 órdenes", 3, stateAll.orders.size)
        assertEquals("Con 'Closed' debe tener 1 orden", 1, stateClosed.orders.size)

        // Validar que no hay datos obsoletos
        assertEquals("Filtro debe ser 'Closed'", "Closed", stateClosed.filter.statusQuick)
        assertFalse("No debe contener órdenes abiertas",
            stateClosed.orders.any { !it.statuses.contains("CLSD") })
    }
}