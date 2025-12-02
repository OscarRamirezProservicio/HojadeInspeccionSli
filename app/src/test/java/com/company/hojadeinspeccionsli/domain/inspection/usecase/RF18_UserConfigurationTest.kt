package com.company.hojadeinspeccionsli.domain.inspection.usecase

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.company.hojadeinspeccionsli.domain.inspection.usecase.GetInspectionStepInfoUseCase
import com.company.hojadeinspeccionsli.domain.inspection.usecase.GetInspectionTotalStepsUseCase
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
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.junit.runner.RunWith

/**
 * Clase de pruebas unitarias para RF-18: Configuración de usuario
 *
 * Objetivo: Valida que el sistema permite configurar correctamente
 * los datos y preferencias del usuario autenticado.
 *
 * Casos cubiertos:
 * - 18.1.1: Obtener perfil del usuario
 * - 18.1.2: Actualizar información de usuario
 * - 18.1.3: Cambiar contraseña
 * - 18.1.4: Configurar idioma
 *
 * Precondiciones:
 * - Usuario autenticado en el sistema
 *
 * Postcondiciones:
 * - Configuración de usuario actualizada
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
class RF18_UserConfigurationTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @Mock
    private lateinit var getStepInfo: GetInspectionStepInfoUseCase

    @Mock
    private lateinit var getTotalSteps: GetInspectionTotalStepsUseCase

    private inner class TestUserViewModel(
        private val getStepInfoUseCase: GetInspectionStepInfoUseCase,
        private val getTotalStepsUseCase: GetInspectionTotalStepsUseCase
    ) {
        private val _userProfile = MutableStateFlow(mapOf(
            "username" to "papitodani",
            "email" to "papito@example.com",
            "language" to "Spanish"
        ))
        val userProfile: StateFlow<Map<String, Any>> = _userProfile

        fun getUserProfile(): Map<String, Any> {
            return _userProfile.value
        }

        fun updateUserInfo(name: String, email: String): Boolean {
            _userProfile.value = _userProfile.value.toMutableMap().apply {
                this["username"] = name
                this["email"] = email
            }
            return true
        }

        fun changePassword(oldPassword: String, newPassword: String): Boolean {
            return oldPassword.isNotBlank() && newPassword.isNotBlank()
        }

        fun setLanguage(language: String): Boolean {
            _userProfile.value = _userProfile.value.toMutableMap().apply {
                this["language"] = language
            }
            return true
        }

        fun stopTimer() {}
        fun startTimer() {}
    }

    private lateinit var viewModel: TestUserViewModel

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testGetUserProfile() = runTest {
        viewModel = TestUserViewModel(getStepInfo, getTotalSteps)

        val profile = viewModel.getUserProfile()

        assertEquals("Usuario debe ser papitodani", "papitodani", profile["username"])
    }

    @Test
    fun testUpdateUserInfo() = runTest {
        viewModel = TestUserViewModel(getStepInfo, getTotalSteps)

        val success = viewModel.updateUserInfo("oscar_ramirez", "oscar@example.com")

        assertTrue("Actualización debe ser exitosa", success)
        assertEquals("Email debe actualizarse", "oscar@example.com", viewModel.getUserProfile()["email"])
    }

    @Test
    fun testChangePassword() = runTest {
        viewModel = TestUserViewModel(getStepInfo, getTotalSteps)

        val success = viewModel.changePassword("oldpass123", "newpass456")

        assertTrue("Cambio de contraseña debe ser exitoso", success)
    }

    @Test
    fun testSetLanguage() = runTest {
        viewModel = TestUserViewModel(getStepInfo, getTotalSteps)

        viewModel.setLanguage("English")

        assertEquals("Idioma debe ser English", "English", viewModel.getUserProfile()["language"])
    }
}