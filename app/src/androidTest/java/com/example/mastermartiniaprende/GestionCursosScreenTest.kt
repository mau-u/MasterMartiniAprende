package com.example.mastermartiniaprende

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mastermartiniaprende.data.local.AppDatabase
import com.example.mastermartiniaprende.data.local.SessionManager
import com.example.mastermartiniaprende.network.ApiClients
import com.example.mastermartiniaprende.network.CursoRequest
import com.example.mastermartiniaprende.repository.AppRepository
import com.example.mastermartiniaprende.ui.screens.GestionCursosScreen
import com.example.mastermartiniaprende.viewmodel.CatalogoViewModel
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GestionCursosScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: AppDatabase
    private lateinit var viewModel: CatalogoViewModel

    @Before
    fun preparar() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val sessionManager = SessionManager(context)
        val repository = AppRepository(database.appDao(), ApiClients(sessionManager), sessionManager)
        viewModel = CatalogoViewModel(repository)
    }

    @After
    fun cerrarBaseDatos() {
        database.close()
    }

    @Test
    fun muestraElMensajeDelViewModelEnLaPantallaDeGestion() {
        var guardado = true
        viewModel.crearCurso(
            CursoRequest("Curso de prueba", "Pastelería", "Descripción", "Inicial", 1, "pasteleria")
        ) { guardado = it }

        assertFalse(guardado)

        composeRule.setContent {
            MaterialTheme {
                GestionCursosScreen(
                    viewModel = viewModel,
                    rolUsuario = "EMPRENDEDOR",
                    onVolver = {}
                )
            }
        }

        composeRule.onNodeWithText(
            "Solo instructores y administradores pueden gestionar cursos."
        ).assertIsDisplayed()
    }
}
