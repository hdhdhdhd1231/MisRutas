package com.example.misrutas.navegacion

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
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
import androidx.activity.compose.BackHandler
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import com.example.misrutas.datos.LugarComunRepository
import com.example.misrutas.pantallas.PantallaComunes


@Composable
fun AppPantallas() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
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
    var mensaje by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val visitasFiltradas = visitas.filter { visita ->
        visita.nombre.uppercase().contains(busqueda.trim().uppercase()) && (categoriaFiltro == null || visita.categoria == categoriaFiltro)
    }
    val lugaresComunes = LugarComunRepository.obtenerLugares().filter { lugar ->
        categoriaFiltro == null || lugar.categoria == categoriaFiltro
    }
    val visitaAEditar = visitas.find { it.id == visitaAEditarId }
    val visitaABorrar = visitas.find { it.id == visitaABorrarId }
    val entrada by navController.currentBackStackEntryAsState()
    val destino = entrada?.destination
    val enAreaPrincipal = destino?.hierarchy?.any { it.route == Rutas.PRINCIPAL } == true
    val esNivelSuperior = destino.esNivelSuperior()
    val titulo = when (destino?.route) {
        Rutas.LISTA -> "Mis visitas"
        Rutas.DETALLE -> "Detalle"
        Rutas.COMUNES -> "Recomendados"
        else -> "Inicio"
    }

    fun cerrarSesion() {
        scope.launch {
            drawerState.close()
            AuthRepository.cerrarSesion(context)
            navController.navigate(Rutas.AUTH) {
                popUpTo(Rutas.PRINCIPAL) { inclusive = true }
            }
        }
    }

    LaunchedEffect(mensaje) {
        mensaje?.let { texto ->
            snackbarHostState.showSnackbar(texto)
            mensaje = null
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = esNivelSuperior,
        drawerContent = {
            ContenidoMenuLateral(
                correo = AuthRepository.correoActual(),
                destino = destino,
                alPulsarSeccion = { seccion ->
                    scope.launch { drawerState.close() }
                    navController.irASeccion(seccion.ruta)
                },
                alCerrarSesion = { cerrarSesion() }
            )
        }
    ) {
        Scaffold(
            topBar = {
                if (enAreaPrincipal) {
                    BarraSuperior(
                        titulo = titulo,
                        esNivelSuperior = esNivelSuperior,
                        categoriaFiltro = categoriaFiltro,
                        mostrarAnadir = destino.route != Rutas.COMUNES,
                        alAbrirMenu = { scope.launch { drawerState.open() } },
                        alVolver = { navController.navigateUp() },
                        alAnadir = { dialogoAltaAbierto = true },
                        alFiltrar = { categoria ->
                            categoriaFiltro = categoria
                            if (destino.route != Rutas.COMUNES) navController.irASeccion(Rutas.LISTA)
                        },
                        alCerrarSesion = { cerrarSesion() }
                    )
                }
            },
            bottomBar = {
                if (esNivelSuperior) {
                    BarraInferior(
                        destino = destino,
                        alPulsarSeccion = { seccion -> navController.irASeccion(seccion.ruta) }
                    )
                }
            },
            floatingActionButton = {
                if (destino?.route == Rutas.LISTA) {
                    FloatingActionButton(onClick = { dialogoAltaAbierto = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Añadir visita")
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = destinoInicial,
                modifier = Modifier.padding(paddingValues),
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Start,
                        tween(300)
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Start,
                        tween(300)
                    )
                },
                popEnterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.End,
                        tween(300)
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.End,
                        tween(300)
                    )
                }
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
                                        mensaje =
                                            "Sesión iniciada como ${AuthRepository.correoActual()}"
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
                                            mensaje =
                                                "Sesión iniciada como ${AuthRepository.correoActual()}"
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
                                        confirmacion =
                                            "Si el correo existe, recibirás un enlace para cambiar la contraseña"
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
                            alCambiarBusqueda = { busqueda = it },
                            alPulsarVisita = { visita -> navController.navigate(Rutas.detalle(visita.id)) }
                        )
                    }

                    composable(
                        route = Rutas.DETALLE,
                        arguments = listOf(navArgument("visitaId") { type = NavType.StringType })
                    ) { entradaDetalle ->
                        val visitaId = entradaDetalle.arguments?.getString("visitaId")
                        val visita = visitas.find { it.id == visitaId }
                        if (visita != null) {
                            PantallaDetalle(
                                visita = visita,
                                alEditar = { visitaAEditarId = visita.id },
                                alBorrar = { visitaABorrarId = visita.id }
                            )
                        }
                    }

                    composable(Rutas.COMUNES) {
                        PantallaComunes(
                            lugares = lugaresComunes,
                            categoriaFiltro = categoriaFiltro
                        )
                    }
                }
            }

            BackHandler(enabled = drawerState.isOpen) {
                scope.launch { drawerState.close() }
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
            alCancelar = { visitaAEditarId = null },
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
                visitaAEditarId = null
                mensaje = "Visita actualizada"
            }
        )
    }

    visitaABorrar?.let { visita ->
        ConfirmarBorradoDialogo(
            visita = visita,
            alCancelar = { visitaABorrarId = null },
            alConfirmar = {
                VisitaRepository.borrarVisita(visita.id)
                visitas = VisitaRepository.obtenerVisitas()
                visitaABorrarId = null
                mensaje = "Visita '${visita.nombre}' eliminada"
                navController.popBackStack()
            }
        )
    }
}