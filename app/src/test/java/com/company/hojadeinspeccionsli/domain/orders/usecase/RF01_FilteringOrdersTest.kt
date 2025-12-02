package com.company.hojadeinspeccionsli.domain.orders.usecase

import com.company.hojadeinspeccionsli.data.orders.ProductionOrdersRepository
import com.company.hojadeinspeccionsli.domain.orders.model.OrdersFilter
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse

/**
 * Clase de pruebas unitarias para RF-01: Filtrado de órdenes
 *
 * Objetivo: Valida que el caso de uso GetOrdersUseCase retorna las órdenes correctas
 * según el filtro aplicado (All, Open, Closed, Deviation).
 *
 * Casos cubiertos:
 * - 1.1.1: Obtener todas las órdenes con filtro "All"
 * - 1.1.2: Filtrar órdenes con estado "Open"
 * - 1.1.3: Filtrar órdenes con estado "Closed"
 * - 1.1.4: Filtrar órdenes con estado "Deviation"
 * - 1.1.5: Validar tiempo de respuesta con filtro
 *
 * Datos de prueba:
 * - Repositorio: InMemoryOrdersRepository con 5 órdenes precargadas
 * - Órdenes disponibles:
 *   * 10000001: estatus [CRTD, REL, TECO, CNF, CCO] (desviación)
 *   * 10000023: estatus [CRTD, REL] (abierta)
 *   * 30000102: estatus [CRTD, REL, TECO, CLSD] (cerrada)
 *   * 100000067: estatus [CRTD, REL, CNF] (desviación)
 *   * 300002301: estatus [CRTD, CNF, CCO] (desviación)
 *
 * Precondiciones globales:
 * - Base de datos tiene 5 órdenes sincronizadas
 * - Conectividad disponible
 * - Cada filtro tiene 150ms de latencia simulada
 */
class RF01_FilteringOrdersTest {

    private lateinit var repository: ProductionOrdersRepository
    private lateinit var useCase: GetOrdersUseCase

    /**
     * Configuración previa a cada prueba
     * Inicializa el repositorio y el caso de uso
     */
    @Before
    fun setUp() {
        repository = ProductionOrdersRepository()
        useCase = GetOrdersUseCase(repository)
    }

    /**
     * Caso de Prueba 1.1.1: Obtener todas las órdenes con filtro "All"
     *
     * Valida que al aplicar el filtro statusQuick = "All", se retorna
     * la lista completa de órdenes (5 en este caso).
     *
     * Pasos:
     * 1. Crear filtro con statusQuick = "All"
     * 2. Invocar useCase(filter)
     * 3. Validar que retorna 5 órdenes
     * 4. Validar que todos los números de orden esperados están presentes
     *
     * Resultado esperado:
     * - Lista con exactamente 5 órdenes
     * - Órdenes: 10000001, 10000023, 30000102, 100000067, 300002301
     *
     * @throws AssertionError si no se retorna la cantidad correcta
     */
    @Test
    fun testGetAllOrdersWithFilterAll() = runTest {
        // Arrange - Preparar filtro
        val filter = OrdersFilter(statusQuick = "All")

        // Act - Ejecutar caso de uso
        val result = useCase(filter)

        // Assert - Validar resultados
        assertEquals("Debe retornar exactamente 5 órdenes", 5, result.size)

        // Validar que contiene los números esperados
        val orderNumbers = result.map { it.number }.toSet()
        val expectedNumbers = setOf("10000001", "10000023", "30000102", "100000067", "300002301")
        assertEquals("Debe contener todas las órdenes esperadas", expectedNumbers, orderNumbers)

        // Validar que cada orden tiene datos completos
        result.forEach { order ->
            assertTrue("Número de orden no debe estar vacío", order.number.isNotBlank())
            assertTrue("Material no debe estar vacío", order.material.isNotBlank())
            assertTrue("Fecha no debe estar vacía", order.date.isNotBlank())
            assertTrue("Máquina no debe estar vacía", order.machineName.isNotBlank())
            assertTrue("Cliente no debe estar vacío", order.clients.isNotBlank())
            assertTrue("Debe tener al menos un estatus", order.statuses.isNotEmpty())
        }
    }

    /**
     * Caso de Prueba 1.1.2: Filtrar órdenes con estado "Open"
     *
     * Valida que el filtro statusQuick = "Open" retorna solo las órdenes
     * que NO contienen el estatus "CLSD" (cerradas).
     *
     * Pasos:
     * 1. Crear filtro con statusQuick = "Open"
     * 2. Invocar useCase(filter)
     * 3. Validar que retorna 4 órdenes (excluyendo la cerrada)
     * 4. Validar que ninguna contiene "CLSD"
     * 5. Validar que la orden cerrada (30000102) no está en el resultado
     *
     * Resultado esperado:
     * - Lista con exactamente 4 órdenes
     * - Órdenes: 10000001, 10000023, 100000067, 300002301
     * - Orden cerrada (30000102) no está presente
     * - Ninguna orden contiene "CLSD" en sus estatus
     *
     * @throws AssertionError si la cantidad o contenido no es correcto
     */
    @Test
    fun testFilterOrdersWithStatusOpen() = runTest {
        // Arrange - Preparar filtro
        val filter = OrdersFilter(statusQuick = "Open")

        // Act - Ejecutar caso de uso
        val result = useCase(filter)

        // Assert - Validar cantidad
        assertEquals("Debe retornar 4 órdenes abiertas", 4, result.size)

        // Validar que NO contiene la orden cerrada
        val closedOrderNumber = "30000102"
        assertFalse(
            "No debe contener la orden cerrada (30000102)",
            result.any { it.number == closedOrderNumber }
        )

        // Validar que ninguna orden contiene "CLSD"
        result.forEach { order ->
            assertFalse(
                "Orden ${order.number} no debe contener estatus CLSD",
                order.statuses.contains("CLSD")
            )
        }

        // Validar órdenes esperadas
        val orderNumbers = result.map { it.number }.toSet()
        val expectedNumbers = setOf("10000001", "10000023", "100000067", "300002301")
        assertEquals("Debe contener exactamente estas órdenes abiertas", expectedNumbers, orderNumbers)
    }

    /**
     * Caso de Prueba 1.1.3: Filtrar órdenes con estado "Closed"
     *
     * Valida que el filtro statusQuick = "Closed" retorna solo las órdenes
     * que contienen el estatus "CLSD" (cerradas).
     *
     * Pasos:
     * 1. Crear filtro con statusQuick = "Closed"
     * 2. Invocar useCase(filter)
     * 3. Validar que retorna 1 orden
     * 4. Validar que la orden tiene estatus "CLSD"
     * 5. Validar que es la orden esperada (30000102)
     *
     * Resultado esperado:
     * - Lista con exactamente 1 orden
     * - Orden: 30000102
     * - Orden contiene "CLSD" en sus estatus
     *
     * @throws AssertionError si no retorna exactamente la orden cerrada
     */
    @Test
    fun testFilterOrdersWithStatusClosed() = runTest {
        // Arrange - Preparar filtro
        val filter = OrdersFilter(statusQuick = "Closed")

        // Act - Ejecutar caso de uso
        val result = useCase(filter)

        // Assert - Validar cantidad
        assertEquals("Debe retornar exactamente 1 orden cerrada", 1, result.size)

        // Validar que es la orden esperada
        val closedOrder = result.first()
        assertEquals("Debe ser la orden 30000102", "30000102", closedOrder.number)

        // Validar que contiene "CLSD"
        assertTrue(
            "Orden cerrada debe contener estatus CLSD",
            closedOrder.statuses.contains("CLSD")
        )
    }

    /**
     * Caso de Prueba 1.1.4: Filtrar órdenes con estado "Deviation"
     *
     * Valida que el filtro statusQuick = "Deviation" retorna solo las órdenes
     * que contienen estatus "CNF" (Confirmado) o "CCO" (Cierre Comercial).
     *
     * Pasos:
     * 1. Crear filtro con statusQuick = "Deviation"
     * 2. Invocar useCase(filter)
     * 3. Validar que retorna 3 órdenes
     * 4. Validar que todas contienen "CNF" o "CCO"
     * 5. Validar que son las órdenes esperadas
     *
     * Resultado esperado:
     * - Lista con exactamente 3 órdenes
     * - Órdenes: 10000001, 100000067, 300002301
     * - Todas contienen "CNF" o "CCO" en sus estatus
     * - Órdenes sin desviación (10000023) no están presentes
     *
     * @throws AssertionError si la cantidad o contenido no es correcto
     */
    @Test
    fun testFilterOrdersWithStatusDeviation() = runTest {
        // Arrange - Preparar filtro
        val filter = OrdersFilter(statusQuick = "Deviation")

        // Act - Ejecutar caso de uso
        val result = useCase(filter)

        // Assert - Validar cantidad
        assertEquals("Debe retornar 3 órdenes con desviación", 3, result.size)

        // Validar que todas contienen "CNF" o "CCO"
        result.forEach { order ->
            val hasDeviation = order.statuses.any { it == "CNF" || it == "CCO" }
            assertTrue(
                "Orden ${order.number} debe contener CNF o CCO",
                hasDeviation
            )
        }

        // Validar órdenes esperadas
        val orderNumbers = result.map { it.number }.toSet()
        val expectedNumbers = setOf("10000001", "100000067", "300002301")
        assertEquals("Debe contener exactamente estas órdenes con desviación", expectedNumbers, orderNumbers)

        // Validar que NO contiene órdenes sin desviación
        val noDeviationOrder = "10000023"
        assertFalse(
            "No debe contener orden sin desviación (10000023)",
            result.any { it.number == noDeviationOrder }
        )
    }

    /**
     * Caso de Prueba 1.1.5: Validar tiempo de respuesta con filtro
     *
     * Valida que el tiempo de respuesta cumple con el SLA definido:
     * - Tiempo máximo: 2 segundos (2000 ms)
     * - Capacidad: hasta 500 órdenes
     * - En este caso: 5 órdenes con 150 ms de latencia simulada
     *
     * Pasos:
     * 1. Registrar tiempo inicial
     * 2. Invocar useCase con filtro "All"
     * 3. Registrar tiempo final
     * 4. Calcular diferencia
     * 5. Validar que es menor a 2 segundos
     * 6. Validar que retorna datos correctos
     *
     * Resultado esperado:
     * - Tiempo de respuesta ≤ 2000 ms
     * - En este caso debe ser cercano a 150 ms (latencia simulada)
     * - Datos retornados son correctos (5 órdenes)
     *
     * @throws AssertionError si el tiempo excede el SLA
     */
    @Test
    fun testFilterOrdersResponseTime() = runTest {
        // Arrange - Preparar filtro
        val filter = OrdersFilter(statusQuick = "All")
        val maxResponseTime = 2000L  // SLA: máximo 2 segundos

        // Act - Registrar tiempo y ejecutar caso de uso
        val startTime = System.currentTimeMillis()
        val result = useCase(filter)
        val endTime = System.currentTimeMillis()

        // Calcular tiempo de respuesta
        val responseTime = endTime - startTime

        // Assert - Validar tiempo de respuesta
        assertTrue(
            "Tiempo de respuesta (${responseTime}ms) debe ser menor a ${maxResponseTime}ms",
            responseTime <= maxResponseTime
        )

        // Validar que retorna datos correctos
        assertEquals("Debe retornar 5 órdenes", 5, result.size)
    }

    /**
     * Caso de Prueba 1.1.6: Validar estructura de datos de órdenes
     *
     * Valida que cada orden retornada contiene todos los campos requeridos
     * y que ninguno está vacío o nulo.
     *
     * Pasos:
     * 1. Obtener todas las órdenes
     * 2. Para cada orden, validar que todos los campos están presentes
     * 3. Validar que los campos de colección tienen al menos un elemento
     *
     * Resultado esperado:
     * - Todas las órdenes tienen número, material, fecha, máquina, cliente
     * - Todas las órdenes tienen al menos un estatus
     * - Ningún campo está vacío
     *
     * @throws AssertionError si algún campo está vacío o nulo
     */
    @Test
    fun testOrdersDataStructureIntegrity() = runTest {
        // Arrange - Preparar filtro
        val filter = OrdersFilter(statusQuick = "All")

        // Act - Obtener todas las órdenes
        val result = useCase(filter)

        // Assert - Validar integridad de datos
        assertTrue("Debe retornar al menos una orden", result.isNotEmpty())

        result.forEach { order ->
            // Validar campos de texto
            assertTrue("Número de orden no debe estar vacío", order.number.isNotBlank())
            assertTrue("Material no debe estar vacío", order.material.isNotBlank())
            assertTrue("Fecha no debe estar vacía", order.date.isNotBlank())
            assertTrue("Máquina no debe estar vacía", order.machineName.isNotBlank())
            assertTrue("Órdenes de venta no deben estar vacías", order.salesOrder.isNotBlank())
            assertTrue("Cliente no debe estar vacío", order.clients.isNotBlank())
            assertTrue("Número de cambio no debe estar vacío", order.changeNumber.isNotBlank())

            // Validar colecciones
            assertTrue("Debe tener al menos un estatus", order.statuses.isNotEmpty())
            order.statuses.forEach { status ->
                assertTrue("Cada estatus no debe estar vacío", status.isNotBlank())
            }
        }
    }

    /**
     * Caso de Prueba 1.1.7: Validar que filtros excluyentes funcionan correctamente
     *
     * Valida que los filtros "Open" y "Closed" son mutuamente excluyentes:
     * Una orden no puede estar tanto abierta como cerrada.
     *
     * Pasos:
     * 1. Obtener órdenes con filtro "Open"
     * 2. Obtener órdenes con filtro "Closed"
     * 3. Validar que no hay intersección entre los dos resultados
     * 4. Validar que la unión de ambos es menor a la lista completa
     *
     * Resultado esperado:
     * - Órdenes Open + Órdenes Closed = 5 (todas las órdenes)
     * - No hay órdenes que aparezcan en ambos filtros
     *
     * @throws AssertionError si hay intersección entre filtros
     */
    @Test
    fun testFiltersAreExclusive() = runTest {
        // Arrange - Preparar filtros
        val openFilter = OrdersFilter(statusQuick = "Open")
        val closedFilter = OrdersFilter(statusQuick = "Closed")
        val allFilter = OrdersFilter(statusQuick = "All")

        // Act - Obtener órdenes con cada filtro
        val openOrders = useCase(openFilter).map { it.number }.toSet()
        val closedOrders = useCase(closedFilter).map { it.number }.toSet()
        val allOrders = useCase(allFilter).map { it.number }.toSet()

        // Assert - Validar exclusividad
        val intersection = openOrders.intersect(closedOrders)
        assertEquals(
            "No debe haber órdenes que aparezcan en Open y Closed",
            0,
            intersection.size
        )

        // Validar que la unión es igual a todas las órdenes
        val union = openOrders.union(closedOrders)
        assertEquals(
            "La unión de Open y Closed debe ser todas las órdenes",
            allOrders,
            union
        )
    }

    /**
     * Caso de Prueba 1.1.8: Validar que órdenes con desviación están en estado Open
     *
     * Valida que todas las órdenes con desviación (CNF, CCO) también están
     * en estado abierto (no cerradas).
     *
     * Pasos:
     * 1. Obtener órdenes con filtro "Deviation"
     * 2. Obtener órdenes con filtro "Open"
     * 3. Validar que todas las órdenes con desviación están en el conjunto de abiertas
     *
     * Resultado esperado:
     * - Todas las órdenes con desviación también están abiertas
     * - No existen órdenes cerradas con desviación
     *
     * @throws AssertionError si hay una orden cerrada con desviación
     */
    @Test
    fun testDeviationOrdersAreAlwaysOpen() = runTest {
        // Arrange - Preparar filtros
        val deviationFilter = OrdersFilter(statusQuick = "Deviation")
        val openFilter = OrdersFilter(statusQuick = "Open")

        // Act - Obtener órdenes con cada filtro
        val deviationOrders = useCase(deviationFilter).map { it.number }.toSet()
        val openOrders = useCase(openFilter).map { it.number }.toSet()

        // Assert - Validar que todas las desviaciones están abiertas
        assertTrue(
            "Todas las órdenes con desviación deben estar abiertas",
            openOrders.containsAll(deviationOrders)
        )
    }
}