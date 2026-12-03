package com.example.mastermartiniaprende.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mastermartiniaprende.model.Curso
import com.example.mastermartiniaprende.model.CalculadoraProgreso
import com.example.mastermartiniaprende.repository.AppRepository
import com.example.mastermartiniaprende.repository.CursoRepository
import com.example.mastermartiniaprende.network.CursoRequest
import kotlinx.coroutines.launch
import retrofit2.HttpException

class CatalogoViewModel(private val repository: AppRepository) : ViewModel() {
    var cursos = mutableStateOf(CursoRepository.obtenerCursos())
        private set

    private val emailUsuario = mutableStateOf<String?>(null)
    private val clasesCompletadas = mutableStateOf<Map<Int, Set<Int>>>(emptyMap())
    private val fotosResultado = mutableStateOf<Map<Int, String>>(emptyMap())
    private val cursosInscritos = mutableStateOf<Set<Int>>(emptySet())
    var mensaje = mutableStateOf("")
        private set
    var rolUsuario = mutableStateOf("EMPRENDEDOR")
        private set
    var administrandoCursos = mutableStateOf(false)
        private set
    var creandoCurso = mutableStateOf(false)
        private set

    fun cargarUsuario(email: String, rol: String? = null, onListo: () -> Unit) {
        val emailNormalizado = email.trim().lowercase()
        emailUsuario.value = emailNormalizado
        if (rol != null) rolUsuario.value = rol.trim().uppercase()
        administrandoCursos.value = rolUsuario.value in setOf("INSTRUCTOR", "ADMINISTRADOR")
        cursosInscritos.value = emptySet()
        clasesCompletadas.value = emptyMap()
        fotosResultado.value = emptyMap()

        viewModelScope.launch {
            try {
                cursos.value = repository.obtenerCursos()
                val datos = repository.cargarDatosCursos(emailNormalizado)
                cursosInscritos.value = datos.cursosInscritos
                clasesCompletadas.value = datos.clasesCompletadas
                fotosResultado.value = datos.fotosResultado
                mensaje.value = ""
            } catch (error: Exception) {
                mensaje.value = "No se pudieron cargar tus cursos guardados."
            } finally {
                onListo()
            }
        }
    }

    fun cerrarSesion() {
        emailUsuario.value = null
        cursosInscritos.value = emptySet()
        clasesCompletadas.value = emptyMap()
        fotosResultado.value = emptyMap()
        mensaje.value = ""
        rolUsuario.value = "EMPRENDEDOR"
        administrandoCursos.value = false
    }

    fun refrescarCatalogo() {
        viewModelScope.launch {
            try {
                cursos.value = repository.obtenerCursos()
                mensaje.value = ""
            } catch (_: Exception) {
                mensaje.value = "No se pudo actualizar el catálogo desde el servidor."
            }
        }
    }

    private fun rechazarGestionCursos(): Boolean {
        if (administrandoCursos.value) return false
        mensaje.value = "Solo instructores y administradores pueden gestionar cursos."
        return true
    }

    fun crearCurso(request: CursoRequest, alGuardar: (Boolean) -> Unit = {}) {
        if (rechazarGestionCursos()) {
            alGuardar(false)
            return
        }
        if (creandoCurso.value) return

        creandoCurso.value = true
        mensaje.value = "Creando curso..."
        viewModelScope.launch {
            try {
                val curso = repository.guardarCurso(request)
                cursos.value = cursos.value + curso
                mensaje.value = "Curso creado en el catálogo."
                alGuardar(true)
            } catch (error: HttpException) {
                mensaje.value = when (error.code()) {
                    401 -> "Tu sesión venció. Inicia sesión nuevamente para crear cursos."
                    403 -> "El servidor no autorizó crear el curso. Inicia sesión con una cuenta de instructor o administrador."
                    400 -> "El servidor rechazó los datos del curso. Revisa los campos obligatorios."
                    else -> "No se pudo crear el curso (HTTP ${error.code()}). Comprueba el servicio de catálogo."
                }
                alGuardar(false)
            } catch (_: Exception) {
                mensaje.value = "No se pudo crear el curso. Revisa que esté activo el servicio de catálogo."
                alGuardar(false)
            } finally {
                creandoCurso.value = false
            }
        }
    }

    fun actualizarCurso(id: Int, request: CursoRequest, alGuardar: (Boolean) -> Unit = {}) {
        if (rechazarGestionCursos()) {
            alGuardar(false)
            return
        }
        viewModelScope.launch {
            try {
                val curso = repository.actualizarCurso(id, request)
                cursos.value = cursos.value.map { if (it.id == id) curso else it }
                mensaje.value = "Curso actualizado."
                alGuardar(true)
            } catch (_: Exception) {
                mensaje.value = "No se pudo actualizar el curso."
                alGuardar(false)
            }
        }
    }

    fun eliminarCurso(id: Int, alEliminar: (Boolean) -> Unit = {}) {
        if (rechazarGestionCursos()) {
            alEliminar(false)
            return
        }
        viewModelScope.launch {
            try {
                repository.eliminarCurso(id)
                cursos.value = cursos.value.filterNot { it.id == id }
                mensaje.value = "Curso retirado del catálogo."
                alEliminar(true)
            } catch (_: Exception) {
                mensaje.value = "No se pudo retirar el curso."
                alEliminar(false)
            }
        }
    }

    fun obtenerCursoPorId(id: Int): Curso? = cursos.value.find { it.id == id }

    fun cursosGestionables(): List<Curso> = if (rolUsuario.value == "ADMINISTRADOR") {
        cursos.value
    } else {
        cursos.value.filter { it.instructorEmail.equals(emailUsuario.value, ignoreCase = true) }
    }

    fun estaClaseCompletada(cursoId: Int, numeroClase: Int): Boolean =
        clasesCompletadas.value[cursoId]?.contains(numeroClase) == true

    fun alternarClaseCompletada(cursoId: Int, numeroClase: Int) {
        val email = emailUsuario.value ?: return
        val actuales = clasesCompletadas.value[cursoId].orEmpty()
        val quedaraCompletada = numeroClase !in actuales
        val actualizadas = if (quedaraCompletada) {
            actuales + numeroClase
        } else {
            actuales - numeroClase
        }
        clasesCompletadas.value = clasesCompletadas.value + (cursoId to actualizadas)

        viewModelScope.launch {
            try {
                repository.guardarProgresoClase(email, cursoId, numeroClase, quedaraCompletada)
            } catch (error: Exception) {
                mensaje.value = "No se pudo guardar el avance de la clase."
            }
        }
    }

    fun cantidadClasesCompletadas(curso: Curso): Int {
        return CalculadoraProgreso.cantidadCompletadas(
            curso.cantidadClases,
            clasesCompletadas.value[curso.id].orEmpty()
        )
    }

    fun progresoCurso(curso: Curso): Int {
        return CalculadoraProgreso.porcentaje(
            curso.cantidadClases,
            clasesCompletadas.value[curso.id].orEmpty()
        )
    }

    fun inscribirCurso(cursoId: Int) {
        val email = emailUsuario.value ?: return
        cursosInscritos.value = cursosInscritos.value + cursoId
        viewModelScope.launch {
            try {
                repository.inscribirCurso(email, cursoId)
            } catch (error: Exception) {
                mensaje.value = "No se pudo guardar la inscripción al curso."
            }
        }
    }

    fun estaInscrito(cursoId: Int): Boolean = cursoId in cursosInscritos.value

    fun obtenerMisCursos(): List<Curso> = cursos.value.filter { it.id in cursosInscritos.value }

    fun obtenerCursosCompletados(): List<Curso> =
        cursos.value.filter { progresoCurso(it) == 100 }

    fun guardarFotoResultado(
        cursoId: Int,
        rutaFoto: String,
        alGuardar: (Boolean) -> Unit
    ) {
        val email = emailUsuario.value
        if (email == null) {
            mensaje.value = "Inicia sesión para guardar tu fotografía."
            alGuardar(false)
            return
        }

        viewModelScope.launch {
            try {
                repository.guardarFotoResultado(email, cursoId, rutaFoto)
                fotosResultado.value = fotosResultado.value + (cursoId to rutaFoto)
                mensaje.value = ""
                alGuardar(true)
            } catch (error: Exception) {
                mensaje.value = "No se pudo guardar la fotografía en el curso."
                alGuardar(false)
            }
        }
    }

    fun obtenerFotoResultado(cursoId: Int): String? = fotosResultado.value[cursoId]

    fun obtenerFotosResultado(): Map<Int, String> = fotosResultado.value.toMap()

    fun obtenerCursosConFoto(): List<Curso> =
        cursos.value.filter { it.id in fotosResultado.value.keys }
}
