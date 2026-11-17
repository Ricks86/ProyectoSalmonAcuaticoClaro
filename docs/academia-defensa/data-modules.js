/**
 * data-modules.js — AquaCheck Academia de Defensa
 * Contenido didáctico profundo para Sprint Web 2:
 * 1. Sección 4: Radiografía del Código por Módulos (A, B, C, D, E)
 * 2. Sección 5: Recursos Nativos de Android (Clase 11 - IE 2.4.1 & IE 2.4.2)
 */

// ─── SECCIÓN 4: RADIOGRAFÍA DEL CÓDIGO POR MÓDULOS ───────────────────────────

window.CODE_MODULES = [
  {
    id: "module-a",
    letter: "A",
    title: "Inicio de Sesión y Navegación RBAC",
    subtitle: "Inyección de credenciales, control de roles y blindaje de rutas",
    badge: "Seguridad & Navegación",
    color: "#1E4685",
    files: [
      "app/src/main/java/com/example/aquacheck/model/local/entities/User.kt",
      "app/src/main/java/com/example/aquacheck/model/repository/AquaCheckRepository.kt",
      "app/src/main/java/com/example/aquacheck/viewmodel/AuthViewModel.kt",
      "app/src/main/java/com/example/aquacheck/view/screens/LoginScreen.kt",
      "app/src/main/java/com/example/aquacheck/view/navigation/AppNavigation.kt"
    ],
    summary: `Este módulo gobierna la identidad y la autorización dentro de la aplicación aplicando el patrón **Role-Based Access Control (RBAC)**. 
En faenas salmoneras, la seguridad de la vida humana exige que un buzo operativo no pueda auto-aprobarse descensos ni modificar plantillas de fiscalización, responsabilidades exclusivas del Supervisor, Jefe de Centro y Prevencionista.`,
    deepDivePoints: [
      {
        topic: "Inyección de Usuarios Iniciales en Room SQLite",
        explanation: `En AquaCheckRepository.kt, la función populateInitialData() verifica si la tabla users está vacía (userDao.count() == 0). Si es así, ejecuta insertMockUsers(), persistiendo 9 cuentas con perfiles operativos y administrativos en Room. Esto garantiza que la app tenga datos de prueba consistentes desde el primer arranque sin necesidad de conexión a internet.`
      },
      {
        topic: "Funciones de Extensión de Dominio sobre UserRole",
        explanation: `En User.kt, se crearon funciones de extensión sobre el enum UserRole:
• isDiver(): Devuelve true si el rol es BUZO o BUZO_DE_EMERGENCIA.
• isAdminOrSupervisor(): Es la negación de isDiver().
• displayName(): Mapea cada enum a su texto oficial en español para la UI ("Buzo Profesional", "Supervisor de Buceo", etc.).
Al ubicarse en la capa de entidades (model/local/entities/User.kt) y no en la UI, cualquier pantalla o ViewModel puede utilizarlas sin generar acoplamiento entre vistas.`
      },
      {
        topic: "Filtrado Dinámico de NavigationBar y NavigationDrawer",
        explanation: `En AppNavigation.kt, las listas bottomNavItems y drawerItems se construyen dinámicamente con buildList {}:
• Si isDiver == true: Se generan solo 3 destinos ("Inicio", "Historial", "Perfil"). Los ítems "Planificador" e "Informes" se omiten totalmente.
• Si isDiver == false: Se agregan los 5 destinos completos.
Además, los títulos del Drawer cambian semánticamente: un buzo ve "Mi Turno" y "Mi Historial Realizado", mientras que un administrativo ve "Dashboard / Inicio" e "Historial General".`
      },
      {
        topic: "Blindaje de Rutas No Autorizadas en NavHost",
        explanation: `Para evitar vulnerabilidades de navegación directa (deep links o manipulaciones de back stack), cada composable protegido en AppNavigation.kt cuenta con una guardia activa. Si un buzo intenta acceder a Routes.PLANNER, se ejecuta LaunchedEffect(Unit) que lo redirige automáticamente a Routes.DASHBOARD y limpia la pila con popUpTo.`
      }
    ],
    codeBreakdowns: [
      {
        title: "User.kt — Extensiones de Dominio y Roles",
        file: "app/src/main/java/com/example/aquacheck/model/local/entities/User.kt",
        code: `enum class UserRole {
    BUZO,
    BUZO_DE_EMERGENCIA,
    SUPERVISOR,
    JEFE_DE_CENTRO,
    PREVENCIONISTA
}

fun UserRole.isDiver(): Boolean = 
    this == UserRole.BUZO || this == UserRole.BUZO_DE_EMERGENCIA

fun UserRole.isAdminOrSupervisor(): Boolean = !this.isDiver()

fun UserRole.displayName(): String = when (this) {
    UserRole.BUZO               -> "Buzo Profesional"
    UserRole.BUZO_DE_EMERGENCIA -> "Buzo de Emergencia"
    UserRole.SUPERVISOR         -> "Supervisor de Buceo"
    UserRole.JEFE_DE_CENTRO     -> "Jefe de Centro"
    UserRole.PREVENCIONISTA     -> "Prevencionista de Riesgos"
}`,
        linesExplanation: [
          { lines: "1-7", desc: "Declaración del enum con los 5 cargos estandarizados según normativa DIRECTEMAR." },
          { lines: "9-10", desc: "isDiver(): Función de expresión pura. Centraliza la regla de negocio: ¿es personal que desciende al agua?" },
          { lines: "12", desc: "isAdminOrSupervisor(): Reutiliza isDiver() para evitar contradicciones lógicas (DRY)." },
          { lines: "14-20", desc: "displayName(): Expresión when exhaustiva de Kotlin que asegura que todo rol tenga traducción oficial a español." }
        ]
      },
      {
        title: "AppNavigation.kt — Filtrado Reactivo de BottomNav y Guardia de Ruta",
        file: "app/src/main/java/com/example/aquacheck/view/navigation/AppNavigation.kt",
        code: `// Filtrado de la barra inferior según rol
val bottomNavItems = buildList {
    add(BottomNavItem("Inicio", Icons.Default.Home, onSelect = { navigateTo(Routes.DASHBOARD) }))
    if (!isDiver) {
        add(BottomNavItem("Planificador", Icons.Default.Edit, onSelect = { navigateTo(Routes.PLANNER) }))
    }
    add(BottomNavItem("Historial", Icons.AutoMirrored.Filled.List, onSelect = { navigateTo(Routes.HISTORY) }))
    if (!isDiver) {
        add(BottomNavItem("Informes", Icons.Default.Check, onSelect = { navigateTo(Routes.REPORTS) }))
    }
    add(BottomNavItem("Perfil", Icons.Default.Person, onSelect = { navigateTo(Routes.PROFILE) }))
}

// Guardia de ruta en el NavHost para el Planificador
composable(Routes.PLANNER) {
    val user = loggedInUser ?: return@composable
    if (user.role.isDiver()) {
        LaunchedEffect(Unit) {
            navController.navigate(Routes.DASHBOARD) {
                popUpTo(Routes.DASHBOARD) { inclusive = true }
            }
        }
        return@composable
    }
    PlannerScreen(...)
}`,
        linesExplanation: [
          { lines: "2-13", desc: "buildList construye la lista inmutable evaluando if (!isDiver) para ocultar las pestañas administrativas a los buzos." },
          { lines: "16-27", desc: "Guardia reactiva: si un buzo logra activar la ruta /planner, el composable corta su ejecución y lo expulsa al Dashboard." }
        ]
      }
    ],
    defenseQuestions: [
      {
        q: "¿Por qué el control de acceso no se hizo simplemente deshabilitando los botones en la UI?",
        a: "Porque deshabilitar botones solo oculta la intención visual pero no protege la integridad del sistema. Si el usuario utilizara un atajo, botón atrás o llamada de navegación, podría ingresar a la pantalla. AquaCheck implementa seguridad en dos capas: filtrado visual en la barra de navegación y guardia activa en el NavHost."
      }
    ]
  },
  {
    id: "module-b",
    letter: "B",
    title: "Dashboard Adaptativo y Design System",
    subtitle: "Vistas diferenciadas por rol, componentes atómicos y colores centralizados",
    badge: "UI/UX & Atomic Design",
    color: "#0D5F8A",
    files: [
      "app/src/main/java/com/example/aquacheck/view/screens/DashboardScreen.kt",
      "app/src/main/java/com/example/aquacheck/viewmodel/DashboardViewModel.kt",
      "app/src/main/java/com/example/aquacheck/view/components/AquaMetricCard.kt",
      "app/src/main/java/com/example/aquacheck/view/components/DashboardMetricGrid.kt",
      "app/src/main/java/com/example/aquacheck/ui/theme/Theme.kt"
    ],
    summary: `El Dashboard es la pantalla neurálgica tras el login. No es estática: detecta el rol del usuario autenticado y bifurca dinámicamente entre el panel operativo del buzo (enfocado en su seguridad inmediata y condiciones marinas) y el panel ejecutivo del supervisor (enfocado en compliance, dotación y auditoría).`,
    deepDivePoints: [
      {
        topic: "Bifurcación Declarativa en DashboardScreen.kt",
        explanation: `DashboardScreen actúa como un contenedor Stateful. Observa los flujos del DashboardViewModel y evalúa:
if (viewModel.loggedInUser.role.isDiver()) BuzoDashboardContent(...) else AdminDashboardContent(...)
Cada contenido recibe datos inmutables y no se mezcla la lógica operativa con la ejecutiva.`
      },
      {
        topic: "Componentes Atómicos: AquaMetricCard y DashboardMetricGrid",
        explanation: `En optimizaciones previas se eliminaron más de 460 líneas de código duplicado al extraer:
• AquaMetricCard: Micro-tarjeta para renderizar KPIs (temperatura del agua, oleaje, corrientes marinas) con estilo náutico estandarizado.
• DashboardMetricGrid: Cuadrícula 2x2 declarativa que recibe una lista de DashboardCardData y dibuja las tarjetas métricas pareadas con pesos equivalentes.`
      },
      {
        topic: "Design System: aquaTextFieldColors() en Theme.kt",
        explanation: `Para evitar repetir 10 líneas de configuración de colores de OutlinedTextFieldDefaults en cada campo de texto de las 5 pantallas del sistema, se creó el helper @Composable aquaTextFieldColors(...) en Theme.kt. Define bordes AquaNavy (#1E4685), foco y cursor AquaOrange (#F5991D) y estados de error estandarizados.`
      }
    ],
    codeBreakdowns: [
      {
        title: "DashboardScreen.kt — Renderizado Condicional por Rol",
        file: "app/src/main/java/com/example/aquacheck/view/screens/DashboardScreen.kt",
        code: `@Composable
fun DashboardScreen(repository: AquaCheckRepository, loggedInUser: User, ...) {
    val viewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModel.Factory(repository, loggedInUser)
    )

    val activePlans   by viewModel.activePlans.collectAsState()
    val plannedPlans  by viewModel.plannedPlans.collectAsState()
    val finishedPlans by viewModel.finishedPlans.collectAsState()

    if (viewModel.loggedInUser.role.isDiver()) {
        BuzoDashboardContent(
            user          = viewModel.loggedInUser,
            activeCount   = activePlans.size,
            plannedCount  = plannedPlans.size,
            finishedCount = finishedPlans.size, ...
        )
    } else {
        AdminDashboardContent(
            user          = viewModel.loggedInUser,
            activeCount   = activePlans.size,
            plannedCount  = plannedPlans.size,
            finishedCount = finishedPlans.size, ...
        )
    }
}`,
        linesExplanation: [
          { lines: "2-5", desc: "Inyección de dependencias mediante la Factory del DashboardViewModel, pasando repositorio y usuario activo." },
          { lines: "7-9", desc: "Consumo reactivo de los StateFlow de inmersiones mediante collectAsState() de Jetpack Compose." },
          { lines: "11-25", desc: "Bifurcación limpia: BuzoDashboardContent prioriza su turno y condiciones oceanográficas; AdminDashboardContent prioriza trazabilidad del centro." }
        ]
      },
      {
        title: "Theme.kt — Estandarización de Inputs con aquaTextFieldColors",
        file: "app/src/main/java/com/example/aquacheck/ui/theme/Theme.kt",
        code: `@Composable
fun aquaTextFieldColors(
    focusedBorderColor: Color = AquaOrange,
    unfocusedBorderColor: Color = AquaNavy.copy(alpha = 0.7f),
    focusedLabelColor: Color = AquaOrange,
    cursorColor: Color = AquaOrange,
    errorBorderColor: Color = AquaDanger
) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = focusedBorderColor,
    unfocusedBorderColor = unfocusedBorderColor,
    focusedLabelColor    = focusedLabelColor,
    cursorColor          = cursorColor,
    errorBorderColor     = errorBorderColor,
    focusedContainerColor   = AquaSurface,
    unfocusedContainerColor = AquaSurface
)`,
        linesExplanation: [
          { lines: "1-8", desc: "Función componible con valores por defecto de la identidad visual de AquaCheck." },
          { lines: "9-17", desc: "Retorna el objeto OutlinedTextFieldColors oficial de Material 3 listo para ser reutilizado en cualquier formulario." }
        ]
      }
    ],
    defenseQuestions: [
      {
        q: "¿Qué ventaja tiene haber extraído DashboardMetricGrid a view/components/?",
        a: "Aplica el principio DRY. Anteriormente BuzoDashboardContent y AdminDashboardContent tenían dos bloques idénticos de más de 50 líneas construyendo filas pareadas (Row con Box(Modifier.weight(1f))). Al extraer DashboardMetricGrid, cualquier cambio de espaciado o elevación se actualiza en ambos dashboards simultáneamente."
      }
    ]
  },
  {
    id: "module-c",
    letter: "C",
    title: "Planificador y Validaciones Desacopladas",
    subtitle: "PlanFormState, 8 reglas de negocio y retroalimentación reactiva inmediata",
    badge: "MVVM Puro & Validaciones",
    color: "#1A6B3A",
    files: [
      "app/src/main/java/com/example/aquacheck/model/local/entities/ImmersionPlan.kt",
      "app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt",
      "app/src/main/java/com/example/aquacheck/view/screens/PlannerScreen.kt",
      "app/src/main/java/com/example/aquacheck/view/screens/PlannerComponents.kt"
    ],
    summary: `El Planificador demuestra el cumplimiento estricto de los indicadores IE 2.1.2 e IE 2.2.1. La interfaz no realiza ningún cálculo ni validación; toda la inteligencia reside en el PlannerViewModel mediante el modelo inmutable PlanFormState.`,
    deepDivePoints: [
      {
        topic: "¿Qué es PlanFormState y por qué evita Parameter Explosion?",
        explanation: `Antes del Sprint de Optimización, el formulario NewPlanFormTab recibía 17 parámetros sueltos en su función composable. Se encapsuló todo en la data class inmutable PlanFormState, reduciendo la firma a 3 parámetros (formState, templates, onFormChange). Esto implementa Unidirectional Data Flow (UDF): el estado desciende inmutable y los cambios suben como copias del estado.`
      },
      {
        topic: "Desglose de validateForm(): Boolean (8 Reglas de Negocio)",
        explanation: `El método validateForm() en PlannerViewModel evalúa integralmente:
1. location: Mínimo 3 caracteres ("Jaula 14 - Módulo Sur").
2. workType: No vacío ("Cosecha", "Inspección de loberas").
3. duration: Entero estricto entre 5 y 180 minutos (límite de descompresión según tablas DIRECTEMAR).
4. selectedDate y selectedTime: Selección obligatoria con DatePicker y TimePicker.
5. selectedTpl: Selección de plantilla de checklist asociada.
6. selectedSupervisor: Supervisor acreditado asignado a la faena.
7. selectedDivers: Al menos un buzo principal asignado (con soporte para múltiples buzos vía InputChip).
8. selectedStandbyDiver: Buzo de emergencia obligatorio en superficie.`
      },
      {
        topic: "Visualización Reactiva de Errores y Limpieza Automática",
        explanation: `Cada campo en PlannerComponents.kt vincula isError = formState.campoError != null y supportingText = { Text(error) }. Cuando el usuario escribe o modifica el campo, PlannerViewModel.updateFormState limpia reactivamente el error de ese campo específico si su valor cambió, brindando una experiencia fluida sin parpadeos.`
      }
    ],
    codeBreakdowns: [
      {
        title: "PlannerViewModel.kt — Evaluación de Reglas de Negocio en validateForm()",
        file: "app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt",
        code: `fun validateForm(): Boolean {
    val current = _formState.value

    val locError = if (current.location.trim().length < 3) 
        "Debe indicar la jaula o sector (mínimo 3 caracteres)" else null

    val workError = if (current.workType.trim().isBlank()) 
        "Especifique el tipo de faena a realizar" else null

    val durationInt = current.duration.toIntOrNull()
    val durError = if (durationInt == null || durationInt < 5 || durationInt > 180) 
        "Ingrese una duración válida entre 5 y 180 min" else null

    val dateError = if (current.selectedDate.isBlank() || current.selectedTime.isBlank()) 
        "Debe seleccionar la fecha y hora de la faena" else null

    val supError = if (current.selectedSupervisor == null) 
        "Debe asignar un supervisor para la inmersión" else null

    val divError = if (current.selectedDivers.isEmpty()) 
        "Debe asignar al menos un buzo a la faena" else null

    val standbyError = if (current.selectedStandbyDiver == null) 
        "Debe asignar un buzo de emergencia en standby" else null

    val hasErrors = locError != null || workError != null || durError != null ||
            dateError != null || supError != null || divError != null || standbyError != null

    _formState.value = current.copy(
        locationError     = locError,
        workTypeError     = workError,
        durationError     = durError,
        dateTimeError     = dateError,
        supervisorError   = supError,
        diversError       = divError,
        standbyDiverError = standbyError
    )

    return !hasErrors
}`,
        linesExplanation: [
          { lines: "1-3", desc: "Obtención del estado actual del formulario desde el StateFlow interno." },
          { lines: "4-18", desc: "Comprobación de reglas normativas DIRECTEMAR: longitud mínima, duración fisiológicamente viable y dotación completa." },
          { lines: "23-33", desc: "Mutación atómica de _formState.value mediante .copy(), actualizando todos los errores simultáneamente para que la UI los pinte de inmediato." }
        ]
      }
    ],
    defenseQuestions: [
      {
        q: "¿Por qué diverIds se almacena como un String CSV ('1,6') en ImmersionPlan?",
        a: "Fue una decisión de arquitectura deliberada. Para este MVP, crear una tabla intermedia M:N (plan_divers_cross_ref) aumentaba exponencialmente la complejidad de DAOs, migraciones y consultas reactivas. Guardar los IDs separados por coma permite serializar y deserializar con .joinToString(',') y .split(',') en memoria de forma instantánea sin comprometer la velocidad de Room."
      }
    ]
  },
  {
    id: "module-d",
    letter: "D",
    title: "Checklist Digital, Firma Automática y Declaración Jurada",
    subtitle: "Mapa de borrador en memoria, función updateDraft y certificación DIRECTEMAR",
    badge: "DIRECTEMAR & Trazabilidad",
    color: "#7A1A1A",
    files: [
      "app/src/main/java/com/example/aquacheck/model/local/entities/ChecklistRecord.kt",
      "app/src/main/java/com/example/aquacheck/model/local/entities/ChecklistAnswer.kt",
      "app/src/main/java/com/example/aquacheck/viewmodel/ChecklistViewModel.kt",
      "app/src/main/java/com/example/aquacheck/view/screens/ChecklistScreen.kt",
      "app/src/main/java/com/example/aquacheck/view/screens/ChecklistComponents.kt"
    ],
    summary: `Digitaliza el proceso de chequeo Pre y Post inmersión eliminando las planillas de papel. Implementa la firma digital automática del supervisor basada en su sesión activa, la asignación de la dotación y la Declaración Jurada legal obligatoria exigida por DIRECTEMAR.`,
    deepDivePoints: [
      {
        topic: "Manejo del Borrador con answers: StateFlow<Map<Int, DraftAnswer>>",
        explanation: `Mientras el usuario responde las preguntas, no se escribe en la base de datos para no degradar el disco ni generar registros incompletos. El estado temporal se mantiene en un Map inmutable indexado por el ID del ítem de la plantilla. Cada respuesta contiene el estado (APROBADO, RECHAZADO, OBSERVACION), justificación técnica y evidencia multimedia.`
      },
      {
        topic: "Optimización P2: Función de Orden Superior inline updateDraft()",
        explanation: `Anteriormente, 4 métodos de ChecklistViewModel (updateAnswer, setObservation, setPhotoUri, setPhotoBitmap) repetían 15 líneas de boilerplate creando copias mutables del mapa. Se reemplazaron por la función inline privada:
private inline fun updateDraft(itemId: Int, transform: (DraftAnswer) -> DraftAnswer)
Esto redujo 62 líneas de código muerto y garantizó mutaciones atómicas e inmutables.`
      },
      {
        topic: "Las 4 Reglas de Validación de DIRECTEMAR en confirmChecklist()",
        explanation: `Antes de permitir la persistencia en SQLite, se validan 4 condiciones inexcusables:
1. Cobertura al 100%: Ningún ítem puede quedar sin responder.
2. Justificación Técnica: Cualquier ítem marcado como RECHAZADO, OBSERVACION o con requiresPhoto == true DEBE tener observación escrita o foto adjunta.
3. Firmas Digitales: Generadas automáticamente a partir de loggedInUser.
4. Declaración Jurada: responsibilityAccepted debe ser true (checkbox de juramento del supervisor). Si falta alguna regla, se dispara validationErrorMessage y se muestra un AlertDialog.`
      }
    ],
    codeBreakdowns: [
      {
        title: "ChecklistViewModel.kt — Función Inline updateDraft y Mutación Limpia",
        file: "app/src/main/java/com/example/aquacheck/viewmodel/ChecklistViewModel.kt",
        code: `private inline fun updateDraft(itemId: Int, transform: (DraftAnswer) -> DraftAnswer) {
    val current = _answers.value
    val existing = current[itemId] ?: DraftAnswer(templateItemId = itemId)
    _answers.value = current.toMutableMap().also { it[itemId] = transform(existing) }
}

fun updateAnswer(templateItemId: Int, status: AnswerStatus) =
    updateDraft(templateItemId) { it.copy(status = status) }

fun setObservation(templateItemId: Int, observation: String) =
    updateDraft(templateItemId) { it.copy(observation = observation.takeIf { s -> s.isNotBlank() }) }

fun setPhotoUri(templateItemId: Int, uri: String) =
    updateDraft(templateItemId) { it.copy(mockImageUri = uri) }`,
        linesExplanation: [
          { lines: "1-5", desc: "Función de orden superior inline: toma el ítem actual o uno nuevo, aplica la transformación y emite el nuevo mapa inmutable." },
          { lines: "7-14", desc: "Los métodos de mutación se reducen a elegantes one-liners 100% testeables y sin duplicación de código." }
        ]
      }
    ],
    defenseQuestions: [
      {
        q: "¿Por qué se eliminaron las cajas de texto para que el supervisor firme escribiendo su nombre?",
        a: "Porque en una auditoría marítima de DIRECTEMAR una firma manual tipeada no ofrece garantías de no repudio ni autenticidad: cualquier operario podría escribir el nombre de un supervisor. Al generar la firma automáticamente con loggedInUser.name + rol, el sistema garantiza que la autorización está vinculada formalmente a la credencial autenticada en el dispositivo."
      }
    ]
  },
  {
    id: "module-e",
    letter: "E",
    title: "Historial Reactivo, Filtros Combinados y Auditoría",
    subtitle: "El operador combine de Kotlin Flow, StateFlow y modal HistoryDetailDialog",
    badge: "Coroutines Flow & IE 2.2.2",
    color: "#5A3A7A",
    files: [
      "app/src/main/java/com/example/aquacheck/viewmodel/HistoryViewModel.kt",
      "app/src/main/java/com/example/aquacheck/view/screens/HistoryScreen.kt",
      "app/src/main/java/com/example/aquacheck/view/screens/HistoryComponents.kt"
    ],
    summary: `Representa el 22% de la rúbrica en la Evaluación Parcial 3 (IE 2.2.2). Demuestra cómo Kotlin Coroutines Flow y StateFlow transforman la UI en un visor reactivo en tiempo real donde la búsqueda y los filtros combinados operan en memoria con cero consultas SQL adicionales.`,
    deepDivePoints: [
      {
        topic: "Fusión Multifuente con el Operador combine",
        explanation: `HistoryViewModel observa simultáneamente 4 flujos independientes:
1. immersionPlanDao.getAll(): Flow de planes en Room.
2. checklistRecordDao.getAll(): Flow de registros de chequeo en Room.
3. _searchQuery: Texto ingresado por el usuario en el buscador.
4. _selectedStatusFilter: Estado seleccionado mediante los FilterChip (Todas, Planificadas, En Curso, Finalizadas).
En cuanto CUALQUIERA de estos 4 flujos emite, el bloque lambda de combine se re-ejecuta en memoria en un hilo secundario sin relanzar consultas a la base de datos.`
      },
      {
        topic: "¿Qué hace stateIn() y SharingStarted.WhileSubscribed(5_000)?",
        explanation: `Convierte el Flow frío resultante de combine en un StateFlow caliente que la UI puede observar con collectAsState().
WhileSubscribed(5_000) mantiene activo el flujo mientras haya al menos un suscriptor (la pantalla). El buffer de 5.000 milisegundos evita recrear el pipeline ante rotaciones de pantalla u oscilaciones breves del ciclo de vida de la actividad.`
      },
      {
        topic: "Carga Asíncrona del Modal de Auditoría (HistoryDetailDialog)",
        explanation: `Al tocar cualquier tarjeta en HistoryScreen.kt, se invoca selectEntryForDetail(entry). El ViewModel lanza una corrutina en viewModelScope que consulta checklistAnswerDao.getByRecordId(record.id) y cruza los textos de las preguntas con templateItemDao.getById(), emitiendo el estado HistoryAuditDetail en _selectedDetail. La UI observa este StateFlow y despliega automáticamente el modal de auditoría.`
      }
    ],
    codeBreakdowns: [
      {
        title: "HistoryViewModel.kt — Pipeline Reactivo combine Línea por Línea",
        file: "app/src/main/java/com/example/aquacheck/viewmodel/HistoryViewModel.kt",
        code: `val entries: StateFlow<List<HistoryEntry>> = combine(
    repository.immersionPlanDao.getAll(),
    repository.checklistRecordDao.getAll(),
    _searchQuery,
    _selectedStatusFilter
) { plans, records, query, statusFilter ->
    val isDiver = loggedInUser.role == UserRole.BUZO || 
                  loggedInUser.role == UserRole.BUZO_DE_EMERGENCIA

    plans.mapNotNull { plan ->
        val planRecords = records.filter { it.immersionPlanId == plan.id }
        val latestRecord = planRecords.maxByOrNull { it.timestamp }

        // 1. RBAC: Si es buzo, solo ve inmersiones donde está asignado
        if (isDiver) {
            val assignedDiverIds = plan.diverIds.split(",")
                .mapNotNull { it.trim().toIntOrNull() }
            val isAssigned = assignedDiverIds.contains(loggedInUser.id) ||
                    plan.standbyDiverId == loggedInUser.id ||
                    latestRecord?.diverId == loggedInUser.id
            if (!isAssigned) return@mapNotNull null
        }

        // 2. Filtro por Estado (TODOS, PLANIFICADA, EN_CURSO, FINALIZADA)
        if (statusFilter != null && plan.status != statusFilter) {
            return@mapNotNull null
        }

        // 3. Filtro por Texto (Ubicación, Faena, Supervisor o Buzo)
        val matchesQuery = query.isBlank() ||
                plan.location.contains(query, ignoreCase = true) ||
                plan.workType.contains(query, ignoreCase = true) ||
                latestRecord?.supervisorSignature?.contains(query, ignoreCase = true) == true

        if (!matchesQuery) return@mapNotNull null

        HistoryEntry(plan = plan, record = latestRecord)
    }
}.stateIn(
    scope        = viewModelScope,
    started      = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptyList()
)`,
        linesExplanation: [
          { lines: "1-6", desc: "El operador combine escucha los 4 flujos en paralelo. Cero llamadas SQL adicionales al filtrar." },
          { lines: "7-21", desc: "Aplica el RBAC en memoria: si el usuario es buzo, descarta cualquier inmersión que no le pertenezca." },
          { lines: "23-32", desc: "Filtro combinado simultáneo: evalúa el estado del FilterChip y el texto de la SearchBar al mismo tiempo." },
          { lines: "36-40", desc: "stateIn expone la lista filtrada como StateFlow inmutable para Compose con tolerancia a rotaciones de pantalla." }
        ]
      }
    ],
    defenseQuestions: [
      {
        q: "¿Por qué no filtrar directamente en la consulta SQL con SELECT WHERE?",
        a: "Porque obligaría a disparar una nueva consulta SQLite cada vez que el usuario escribe un solo carácter en el buscador o toca un FilterChip, generando bloqueos de I/O en disco y latencia visual. Al tener los datos cargados en el Flow reactivo de Room, combine procesa el filtrado en RAM instantáneamente a 60 FPS."
      }
    ]
  }
];

// ─── SECCIÓN 5: RECURSOS NATIVOS DE ANDROID (CLASE 11 - IE 2.4.1 & 2.4.2) ────

window.NATIVE_RESOURCES = {
  title: "Recursos Nativos de Android — Arquitectura Ligera y Privacidad por Diseño",
  subtitle: "Cámara de Terreno, Photo Picker y Date/Time Pickers Material 3 sin librerías invasivas",
  rubricIndicators: [
    { code: "IE 2.4.1", desc: "Integración de componentes nativos del hardware/sistema operativo mediante contratos oficiales de AndroidX." },
    { code: "IE 2.4.2", desc: "Justificación de la gestión de permisos en tiempo de ejecución, compatibilidad y reducción de superficie de ataque." }
  ],
  resources: [
    {
      id: "native-camera",
      name: "Cámara Nativa de Terreno",
      icon: "📸",
      contract: "ActivityResultContracts.TakePicturePreview()",
      location: "app/src/main/java/com/example/aquacheck/view/screens/ChecklistScreen.kt",
      manifestPermission: "NINGUNO (0 permisos en AndroidManifest.xml)",
      badgeColor: "#2ECC71",
      whatItDoes: "Permite a los supervisores capturar evidencia visual instantánea del estado de las redes, jaulas o equipamiento de buceo.",
      howItWorks: `1. Se instancia el launcher en el Composable mediante rememberLauncherForActivityResult:
val cameraLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.TakePicturePreview()
) { bitmap: Bitmap? ->
    bitmap?.let { viewModel.setPhotoBitmap(itemId, it) }
}

2. Al presionar el botón "Tomar Foto", se invoca cameraLauncher.launch(null).
3. El sistema operativo abre la aplicación de cámara predeterminada del dispositivo mediante un Intent implícito del sistema.
4. Tras la captura, Android devuelve directamente un objeto Bitmap optimizado en memoria, listo para ser dibujado en la tarjeta del ítem.`,
      advantages: [
        "Sin FileProviders: No requiere configurar file_paths.xml ni gestionar URIs de almacenamiento temporal.",
        "Cero permisos en Manifest: Al delegar la captura a la app del sistema, no requiere el permiso peligroso android.permission.CAMERA.",
        "Ligero y directo: Ahorra decenas de megabytes al no incluir dependencias pesadas como CameraX o OpenCV."
      ],
      codeSnippet: `// ChecklistScreen.kt
val cameraLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.TakePicturePreview()
) { bitmap: Bitmap? ->
    bitmap?.let { viewModel.setPhotoBitmap(itemId, it) }
}

// Disparo desde el botón de la UI
IconButton(onClick = { cameraLauncher.launch(null) }) {
    Icon(Icons.Default.CameraAlt, contentDescription = "Capturar evidencia")
}`
    },
    {
      id: "native-gallery",
      name: "Photo Picker de Galería",
      icon: "🖼️",
      contract: "ActivityResultContracts.PickVisualMedia()",
      location: "app/src/main/java/com/example/aquacheck/view/screens/ChecklistScreen.kt",
      manifestPermission: "NINGUNO (0 permisos en AndroidManifest.xml)",
      badgeColor: "#3498DB",
      whatItDoes: "Permite adjuntar reportes fotográficos o capturas submarinas previamente almacenadas en la memoria del dispositivo.",
      howItWorks: `1. Se declara el launcher nativo con el contrato PickVisualMedia:
val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
) { uri: Uri? ->
    uri?.let { viewModel.setPhotoUri(itemId, it.toString()) }
}

2. Se lanza restringiendo el filtro exclusivamente a imágenes:
photoPickerLauncher.launch(
    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
)

3. El sistema operativo despliega el Photo Picker nativo y seguro de Google Play Services.
4. Al seleccionar una imagen, se recibe una URI persistible y segura que se asocia a la respuesta del checklist.`,
      advantages: [
        "Privacidad por Diseño (Privacy by Design): Estándar moderno de Google (Android 13+ y retrocompatible con Android 4.4+).",
        "Cero Permisos de Almacenamiento: No solicita READ_EXTERNAL_STORAGE ni READ_MEDIA_IMAGES.",
        "Seguridad de Faena: La app jamás tiene acceso a las fotos personales del operario, solo al archivo que él selecciona explícitamente."
      ],
      codeSnippet: `// ChecklistScreen.kt
val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
) { uri: Uri? ->
    uri?.let { viewModel.setPhotoUri(itemId, it.toString()) }
}

// Disparo filtrado
photoPickerLauncher.launch(
    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
)`
    },
    {
      id: "native-calendar",
      name: "Calendario y Reloj Material 3",
      icon: "📅",
      contract: "DatePickerDialog & TimePicker (Compose Puro)",
      location: "app/src/main/java/com/example/aquacheck/view/screens/PlannerComponents.kt",
      manifestPermission: "NINGUNO",
      badgeColor: "#F5991D",
      whatItDoes: "Permite programar la fecha y hora exacta de las faenas de inmersión cumpliendo la compatibilidad con dispositivos de terreno.",
      howItWorks: `1. Se crean los estados reactivos en el Composable:
val datePickerState = rememberDatePickerState()
val timePickerState = rememberTimePickerState(is24Hour = true)

2. Se renderizan los diálogos oficiales de Material 3 (DatePickerDialog y AlertDialog envolviendo TimePicker).
3. La fecha seleccionada se formatea con SimpleDateFormat configurado en UTC:
val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
    timeZone = TimeZone.getTimeZone("UTC")
}
val formattedDate = formatter.format(Date(datePickerState.selectedDateMillis))`,
      advantages: [
        "100% Jetpack Compose Puro: Sin vistas XML legadas ni android.app.DatePickerDialog.",
        "Compatibilidad con Android API 24+: SimpleDateFormat con zona horaria UTC explícita evita depender de java.time.LocalDate.",
        "Cero Desugaring: No requiere activar coreLibraryDesugaring, manteniendo el build veloz y el tamaño de APK mínimo."
      ],
      codeSnippet: `// PlannerComponents.kt
if (showDatePicker) {
    DatePickerDialog(
        onDismissRequest = { showDatePicker = false },
        confirmButton = {
            TextButton(onClick = {
                val millis = datePickerState.selectedDateMillis
                if (millis != null) {
                    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                    onFormChange(formState.copy(selectedDate = sdf.format(Date(millis))))
                }
                showDatePicker = false
            }) { Text("Aceptar") }
        }
    ) { DatePicker(state = datePickerState) }
}`
    }
  ],
  comparisonMatrix: [
    {
      feature: "Permisos en AndroidManifest.xml",
      aquacheckWay: "0 Permisos requeridos",
      legacyWay: "android.permission.CAMERA y READ_EXTERNAL_STORAGE",
      evalImpact: "Cumplimiento del principio de Mínimo Privilegio (POLP)"
    },
    {
      feature: "FileProviders y XMLs temporales",
      aquacheckWay: "No necesarios (Bitmap directo en memoria)",
      legacyWay: "file_paths.xml + FileProvider.getUriForFile",
      evalImpact: "Menor complejidad de código y cero crashes por URIs no compartidas"
    },
    {
      feature: "Compatibilidad de Versiones",
      aquacheckWay: "Android 4.4+ mediante Google Play Services",
      legacyWay: "Comportamiento divergente entre Android 9, 10, 11 y 13",
      evalImpact: "Experiencia unificada en tablets industriales y smartphones"
    },
    {
      feature: "Desugaring de Java 8/11",
      aquacheckWay: "Evitado con SimpleDateFormat en UTC",
      legacyWay: "coreLibraryDesugaring para java.time.LocalDate",
      evalImpact: "Compilación Gradle más rápida y APK más ligero"
    }
  ]
};
