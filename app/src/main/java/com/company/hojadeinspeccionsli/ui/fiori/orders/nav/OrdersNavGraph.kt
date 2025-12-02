package com.company.hojadeinspeccionsli.ui.fiori.orders.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.company.hojadeinspeccionsli.di.OrdersGraph
import com.company.hojadeinspeccionsli.ui.fiori.orders.detail.OrderDetailViewModel
import com.company.hojadeinspeccionsli.ui.fiori.orders.detail.OrderDetailViewModelFactory
import com.company.hojadeinspeccionsli.ui.fiori.orders.detail.ProductionOrderDetailScreen
import com.company.hojadeinspeccionsli.ui.fiori.orders.inspection.*
import com.company.hojadeinspeccionsli.ui.fiori.orders.list.*

@Composable
fun OrdersNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = OrdersRoutes.Orders) {

        composable(OrdersRoutes.Orders) {
            val vm: OrdersViewModel = viewModel(
                factory = OrdersViewModelFactory(
                    getOrders = OrdersGraph.provideGetOrdersUseCase(),
                    ordersRepository = OrdersGraph.provideOrdersRepository()
                )
            )
            val state = vm.uiState.collectAsState().value

            ProductionOrdersScreen(
                viewModel = vm,
                state = state,
                onOrderClick = { number -> navController.navigate(OrdersRoutes.toOrderDetail(number)) }
            )
        }

        composable(
            route = OrdersRoutes.OrderDetailWithArg,
            arguments = listOf(navArgument("orderNumber") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderNumber = backStackEntry.arguments?.getString("orderNumber").orEmpty()
            val vm: OrderDetailViewModel = viewModel(
                factory = OrderDetailViewModelFactory(orderNumber, OrdersGraph.provideGetOrderDetailsUseCase())
            )
            val state = vm.uiState.collectAsState().value

            ProductionOrderDetailScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onContinue = {
                    val number = state.order?.productionOrder ?: "" // <- viene de InMemoryOrdersRepository
                    navController.navigate(OrdersRoutes.toInspectionStep(step = 1, orderNumber = number))
                },
                onTeamSelected = vm::onTeamSelected,
                onShiftSelected = vm::onShiftSelected
            )
        }

        // ---------- Graph anidado para los pasos (misma ViewModel entre pasos) ----------
        navigation(
            startDestination = OrdersRoutes.InspectionStepWithArg,
            route = OrdersRoutes.InspectionGraph
        ) {
            composable(
                route = OrdersRoutes.InspectionStepWithArg,
                arguments = listOf(
                    navArgument("step"){ type = NavType.IntType },
                    navArgument("orderNumber"){ type = NavType.StringType; defaultValue = "" }
                )
            ) { entry ->
                val stepArg = entry.arguments?.getInt("step") ?: 1
                val passedOrderNumber = entry.arguments?.getString("orderNumber").orEmpty()

                val parentEntry = remember(entry) { navController.getBackStackEntry(OrdersRoutes.InspectionGraph) }
                val vm: InspectionViewModel = viewModel(
                    parentEntry,
                    factory = InspectionViewModelFactory(
                        getStepInfo = OrdersGraph.provideGetInspectionStepInfoUseCase(),
                        getTotalSteps = OrdersGraph.provideGetInspectionTotalStepsUseCase()
                    )
                )

                LaunchedEffect(passedOrderNumber) {
                    if (passedOrderNumber.isNotBlank()) vm.setOrderNumber(passedOrderNumber)
                }
                LaunchedEffect(stepArg) { vm.onStepChanged(stepArg) }

                val state = vm.uiState.collectAsState().value

                InspectionStepScreen(
                    state = state,
                    onSelectStep = { target ->
                        vm.onStepChanged(target)
                        val current = OrdersRoutes.toInspectionStep(state.step, state.orderNumber)
                        navController.navigate(OrdersRoutes.toInspectionStep(target, state.orderNumber)) {
                            popUpTo(current) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onContinue = {
                        val next = (state.step + 1).coerceAtMost(state.totalSteps)
                        vm.onStepChanged(next)
                        val current = OrdersRoutes.toInspectionStep(state.step, state.orderNumber)
                        navController.navigate(OrdersRoutes.toInspectionStep(next, state.orderNumber)) {
                            popUpTo(current) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onBack = { vm.stopTimer(); navController.popBackStack() },
                    onStopTimer = vm::stopTimer,
                    onResetTimer = vm::resetActiveTimer,
                    onStartTimer = vm::startTimer,
                    // STEP 2
                    onInsideDiameterSelected = vm::onInsideDiameterSelected,
                    onClearHorizontalChanged = vm::onClearHorizontalChanged,
                    // STEP 3
                    onStep3BorderOpChanged = vm::onStep3BorderOpChanged,
                    onStep3CenterChanged = vm::onStep3CenterChanged,
                    onStep3BorderMotrizChanged = vm::onStep3BorderMotrizChanged,
                    onStep3Retry = vm::onStep3Retry,
                    // Step 4
                    onAddStep4 = vm::addStep4Measurement,
                    onUpdateStep4 = vm::updateStep4Measurement,
                    onSetShowErrors = vm::setShowErrors,
                    // STEP 5
                    onAddStep5 = vm::addStep5Measurement,
                    onUpdateStep5 = vm::updateStep5Measurement,
                    onToggleStep5ItsOk = vm::setStep5ItsOk,
                    // STEP 6
                    onToggleStep6Issue = vm::toggleStep6Issue,
                    onChangeStep6Comment = vm::setStep6Comment,
                    // STEP 7
                    onStep7MaterialTapes = vm::setStep7MaterialTapes,
                    onStep7MaterialKg    = vm::setStep7MaterialKg,
                    onStep7RolloTapes    = vm::setStep7RolloTapes,
                    onStep7RolloKg       = vm::setStep7RolloKg,
                    onStep7PyCTapes      = vm::setStep7PyCTapes,
                    onStep7PyCKg         = vm::setStep7PyCKg,
                    onStep7TakePhotoMaterial = vm::markStep7MaterialPhotoSaved,
                    onStep7TakePhotoRollo    = vm::markStep7RolloPhotoSaved,
                    // STEP 8
                    onToggleStatusAccepted = vm::setStatusAccepted,
                    onChangeStatusComments = vm::setStatusComments,
                    // STEP 9
                    // ...callbacks de otros steps...
                    onSetStep9PyC = vm::setStep9PyC,
                    onSetStep9Comments = vm::setStep9Comments,
                )
            }
        }
    }
}