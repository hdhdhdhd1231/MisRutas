package com.example.misrutas.navegacion

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.misrutas.datos.AuthRepository
import com.example.misrutas.datos.VisitaRepository
import com.example.misrutas.modelo.Visita
import com.example.misrutas.pantallas.ConfirmarBorradoDialogo
import com.example.misrutas.pantallas.FormularioVisitaDialogo
import com.example.misrutas.pantallas.PantallaDetalle
import com.example.misrutas.pantallas.PantallaInicio
import com.example.misrutas.pantallas.PantallaLogin
import com.example.misrutas.pantallas.PantallaPrincipal
import com.example.misrutas.pantallas.PantallaRecuperarClave
import com.example.misrutas.pantallas.PantallaRegistro
import kotlinx.coroutines.launch

@Composable
fun AppPantallas() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val destinoInicial = remember { if (AuthRepository.haySesion()) Rutas.PRINCIPAL else Rutas.AUTH }
    var cargando by remember { mutableStateOf(false) }
    var errorAcceso by remember { mutableStateOf<String?>(null) }
    var confirmacion by remember { mutableStateOf<String?>(null) }
    var visitas by remember { mutableStateOf(VisitaRepository.obtenerVisitas()) }
    var busqueda by rememberSaveable { mutableStateOf("") }
    var categoriaFiltro by rememberSaveable { mutableStateOf<String?>(null) }
    var dialogoAltaAbierto by rememberSaveable { mutableStateOf(false) }
    var visitaAEditarId by rememberSaveable { mutableStateOf<String?>(null) }
    var visitaABorrarId by rememberSaveable { mutableStateOf<String?>(null) }
    var visitaAEditar = visitas.find { it.id == visitaAEditarId }
    var visitaABorrar = visitas.find { it.id == visitaABorrarId }
    var mensaje by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val visitasFiltradas = visitas.filter { visita ->
        visita.nombre.uppercase().contains(busqueda.trim().uppercase()) && (categoriaFiltro == null || visita.categoria == categoriaFiltro)
    }

    LaunchedEffect(mensaje) {
        mensaje?.let { texto ->
            snackbarHostState.showSnackbar(texto)
            mensaje = null
        }
    }

    NavHost(
        navController = navController,
        startDestination = destinoInicial,
        enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(300)) },
        exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(300)) },
        popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(300)) },
        popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(300)) }
    ) {
        navigation(route = Rutas.AUTH, startDestination = Rutas.LOGIN) {
            composable(Rutas.LOGIN) {
                PantallaLogin(
                    cargando = cargando,
                    error = errorAcceso,
                    alEntrar = { email, clave ->
                        cargando = true
                        errorAcceso = null
                        AuthRepository.iniciarSesion(email, clave) { error ->
                            cargando = false
                            if (error == null) {
                                mensaje = "Sesión iniciada como ${AuthRepository.correoActual()}"
                                navController.navigate(Rutas.PRINCIPAL) {
                                    popUpTo(Rutas.AUTH) { inclusive = true }
                                }
                            } else {
                                errorAcceso = error
                            }
                        }
                    },
                    alEntrarConGoogle = {
                        cargando = true
                        errorAcceso = null
                        scope.launch {
                            AuthRepository.iniciarSesionConGoogle(context) { error ->
                                cargando = false
                                if (error == null) {
                                    mensaje = "Sesión iniciada como ${AuthRepository.correoActual()}"
                                    navController.navigate(Rutas.PRINCIPAL) {
                                        popUpTo(Rutas.AUTH) { inclusive = true }
                                    }
                                } else {
                                    errorAcceso = error
                                }
                            }
                        }
                    },
                    alIrARegistro = {
                        errorAcceso = null
                        navController.navigate(Rutas.REGISTRO)
                    },
                    alIrARecuperar = {
                        errorAcceso = null
                        confirmacion = null
                        navController.navigate(Rutas.RECUPERAR_CLAVE)
                    }
                )
            }

            composable(Rutas.REGISTRO) {
                PantallaRegistro(
                    cargando = cargando,
                    error = errorAcceso,
                    alRegistrar = { email, clave ->
                        cargando = true
                        errorAcceso = null
                        AuthRepository.registrar(email, clave) { error ->
                            cargando = false
                            if (error == null) {
                                mensaje = "Cuenta creada. Bienvenido a MisRutas"
                                navController.navigate(Rutas.PRINCIPAL) {
                                    popUpTo(Rutas.AUTH) { inclusive = true }
                                }
                            } else {
                                errorAcceso = error
                            }
                        }
                    },
                    alVolver = {
                        errorAcceso = null
                        navController.popBackStack()
                    }
                )
            }

            composable(Rutas.RECUPERAR_CLAVE) {
                PantallaRecuperarClave(
                    cargando = cargando,
                    error = errorAcceso,
                    confirmacion = confirmacion,
                    alEnviar = { email ->
                        cargando = true
                        errorAcceso = null
                        confirmacion = null
                        AuthRepository.recuperarClave(email) { error ->
                            cargando = false
                            if (error == null) {
                                confirmacion = "Si el correo existe, recibirás un enlace para cambiar la contraseña"
                            } else {
                                errorAcceso = error
                            }
                        }
                    },
                    alVolver = {
                        errorAcceso = null
                        confirmacion = null
                        navController.popBackStack()
                    }
                )
            }
        }

        navigation(route = Rutas.PRINCIPAL, startDestination = Rutas.INICIO) {
            composable(Rutas.INICIO) {
                PantallaInicio(
                    correo = AuthRepository.correoActual(),
                    visitas = visitas,
                    alPulsarVisita = { visita -> navController.navigate(Rutas.detalle(visita.id)) },
                    alVerVisitas = { navController.irASeccion(Rutas.LISTA) }
                )
            }

            composable(Rutas.LISTA) {
                PantallaPrincipal(
                    visitas = visitasFiltradas,
                    busqueda = busqueda,
                    categoriaFiltro = categoriaFiltro,
                    snackbarHostState = snackbarHostState,
                    alCambiarBusqueda = { busqueda = it },
                    alCambiarFiltro = { categoriaFiltro = it },
                    alPulsarVisita = { visita -> navController.navigate(Rutas.detalle(visita.id)) },
                    alPulsarAnadir = { dialogoAltaAbierto = true },
                    alCerrarSesion = {
                        scope.launch {
                            AuthRepository.cerrarSesion(context)
                            navController.navigate(Rutas.AUTH) {
                                popUpTo(Rutas.PRINCIPAL) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(
                route = Rutas.DETALLE,
                arguments = listOf(navArgument("visitaId") { type = NavType.StringType })
            ) { entrada ->
                val visitaId = entrada.arguments?.getString("visitaId")
                val visita = visitas.find { it.id == visitaId }
                if (visita != null) {
                    PantallaDetalle(
                        visita = visita,
                        snackbarHostState = snackbarHostState,
                        alVolver = { navController.popBackStack() },
                        alEditar = { visitaAEditarId = visita.id },
                        alBorrar = { visitaABorrarId = visita.id }
                    )
                }
            }
        }
    }

    if (dialogoAltaAbierto) {
        FormularioVisitaDialogo(
            alCancelar = { dialogoAltaAbierto = false },
            alGuardar = { nombre, fecha, categoria, valoracion, notas ->
                val nueva = Visita(
                    nombre = nombre,
                    fecha = fecha,
                    categoria = categoria,
                    valoracion = valoracion,
                    notas = notas
                )
                VisitaRepository.agregarVisita(nueva)
                visitas = VisitaRepository.obtenerVisitas()
                dialogoAltaAbierto = false
                mensaje = "Visita '${nueva.nombre}' añadida"
            }
        )
    }

    visitaAEditar?.let { visita ->
        FormularioVisitaDialogo(
            visitaAEditar = visita,
            alCancelar = { visitaAEditar = null },
            alGuardar = { nombre, fecha, categoria, valoracion, notas ->
                val actualizada = visita.copy(
                    nombre = nombre,
                    fecha = fecha,
                    categoria = categoria,
                    valoracion = valoracion,
                    notas = notas
                )
                VisitaRepository.actualizarVisita(actualizada)
                visitas = VisitaRepository.obtenerVisitas()
                visitaAEditar = null
                mensaje = "Visita actualizada"
            }
        )
    }

    visitaABorrar?.let { visita ->
        ConfirmarBorradoDialogo(
            visita = visita,
            alCancelar = { visitaABorrar = null },
            alConfirmar = {
                VisitaRepository.borrarVisita(visita.id)
                visitas = VisitaRepository.obtenerVisitas()
                visitaABorrar = null
                mensaje = "Visita '${visita.nombre}' eliminada"
                navController.popBackStack()
            }
        )
    }
}