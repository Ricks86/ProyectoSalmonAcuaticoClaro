/**
 * data-core.js — AquaCheck Academia de Defensa
 * Contiene TODOS los datos educativos: bloques de defensa, nodos MVVM,
 * entidades Room y snippets de código REALES del repositorio.
 */

// ─── SECCIÓN 1: CRONÓMETRO — 6 BLOQUES DE DEFENSA ─────────────────────────────

window.DEFENSE_BLOCKS = [
  {
    id: 1,
    label: "Bloque 1",
    title: "Presentación del Proyecto y Problemática",
    duration: 120, // segundos
    icon: "🌊",
    color: "#1E4685",
    guide: `Abre Android Studio → muestra la pantalla de Login en el emulador.
Di exactamente: "AquaCheck es una app nativa Android en Kotlin que digitaliza y audita el proceso de pre y post-chequeo de seguridad en faenas de buceo acuícola, cumpliendo el D.S. N° 752 de DIRECTEMAR."

Puntos clave a mencionar:
• Problemática real: planillas físicas en centros de engorde → deterioro marino, omisiones humanas, sin trazabilidad.
• Solución: MVVM Estricto + Room SQLite + Coroutines/Flow → 100% digital, auditable.
• Stack: Kotlin, Jetpack Compose, Material 3 Dark, Room, StateFlow.`,
    emulatorActions: [
      "Mostrar pantalla de Login con selector de roles",
      "Hacer clic en 'Supervisor' → navegar al Dashboard",
      "Señalar las métricas ambientales en el Dashboard"
    ],
    filesToOpen: [
      "app/src/main/java/com/example/aquacheck/view/screens/LoginScreen.kt",
      "app/src/main/java/com/example/aquacheck/view/screens/DashboardScreen.kt"
    ],
    defenseTips: [
      "Si preguntan por el DS 752: regula el buceo profesional en Chile, exige dotación mínima (Supervisor + Buzo + Buzo de Emergencia).",
      "Si preguntan por la elección de Compose: APIs declarativas, menos boilerplate que XML, ciclo de vida integrado.",
      "Si preguntan por el rol del RBAC: diferentes vistas según UserRole (BUZO ve solo sus inmersiones, SUPERVISOR ve todo el centro)."
    ]
  },
  {
    id: 2,
    label: "Bloque 2",
    title: "Arquitectura MVVM y Flujo de Datos UDF",
    duration: 180,
    icon: "🏗️",
    color: "#0D5F8A",
    guide: `Abre PlannerViewModel.kt en Android Studio.
Explica el flujo completo desde que el usuario toca "Guardar Plan":

1. UI (PlannerComponents.kt): el botón llama a viewModel.saveNewPlan()
2. ViewModel (PlannerViewModel.kt): validateForm() → si OK → lanza coroutine en viewModelScope
3. Repository (AquaCheckRepository.kt): immersionPlanDao.insert(plan)
4. Room DAO → SQLite → escribe la fila
5. Room emite el nuevo Flow<List<ImmersionPlan>> → stateIn() → StateFlow
6. UI recompone automáticamente via collectAsState()

Señala en el código: el MutableStateFlow privado y el StateFlow público asStateFlow().`,
    emulatorActions: [
      "Navegar a Planificador → pestaña 'Nuevo Plan'",
      "Llenar formulario con datos de ejemplo (Jaula 12, Cosecha, 45 min)",
      "Tocar GUARDAR → mostrar que la lista reactiva se actualiza sola"
    ],
    filesToOpen: [
      "app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt",
      "app/src/main/java/com/example/aquacheck/view/screens/PlannerComponents.kt",
      "app/src/main/java/com/example/aquacheck/model/repository/AquaCheckRepository.kt"
    ],
    defenseTips: [
      "Si preguntan por UDF: Unidirectional Data Flow → eventos suben (UI→VM), estados bajan (VM→UI via StateFlow). Nunca al revés.",
      "Si preguntan por MutableStateFlow vs StateFlow: MutableStateFlow es privado (solo el VM lo muta), StateFlow es público (solo lectura para la UI).",
      "Si preguntan por viewModelScope: coroutine scope ligado al ciclo de vida del ViewModel, se cancela automáticamente cuando el VM se destruye.",
      "Si preguntan por collectAsState(): convierte un Flow/StateFlow en un State<T> de Compose, causando recomposición cuando cambia."
    ]
  },
  {
    id: 3,
    label: "Bloque 3",
    title: "Base de Datos Room SQLite — Entidades y DAOs",
    duration: 180,
    icon: "🗄️",
    color: "#1A6B3A",
    guide: `Abre AquaCheckDatabase.kt en Android Studio.
Explica el patrón Singleton: @Volatile + synchronized(this) garantizan una sola instancia en toda la app.
Muestra los @TypeConverters: SQLite solo guarda primitivos, los enums se serializan como String.

Explica las 6 entidades:
• User → tabla 'users' → UserRole (BUZO, SUPERVISOR, JEFE_DE_CENTRO, etc.)
• Template → plantilla de seguridad para el checklist
• TemplateItem → cada pregunta individual de la plantilla
• ImmersionPlan → el plan de inmersión (diverIds como CSV: "1,6")
• ChecklistRecord → registro firmado del chequeo PRE o POST
• ChecklistAnswer → respuesta ítem por ítem (APROBADO, RECHAZADO, OBSERVACION)

Diferencia: Flow<List<T>> en consultas de LECTURA (reactividad), suspend fun en ESCRITURA (one-shot).`,
    emulatorActions: [
      "Mostrar el checklist en ejecución con ítems de seguridad",
      "Aprobar 2 ítems, rechazar 1 con observación → mostrar validación",
      "Mostrar la firma automática generada desde la cuenta activa"
    ],
    filesToOpen: [
      "app/src/main/java/com/example/aquacheck/model/local/AquaCheckDatabase.kt",
      "app/src/main/java/com/example/aquacheck/model/local/entities/ImmersionPlan.kt",
      "app/src/main/java/com/example/aquacheck/model/local/dao/ImmersionPlanDao.kt"
    ],
    defenseTips: [
      "Si preguntan por diverIds como CSV: decisión deliberada para evitar tabla M:N join. Tradeoff: consultas más simples vs. FK constraints.",
      "Si preguntan por @TypeConverter: Room no serializa enums de Kotlin directamente → fromX convierte enum→String, toX convierte String→enum vía valueOf().",
      "Si preguntan por exportSchema = false: el esquema JSON de Room no se exporta (no necesario para este MVP).",
      "Si preguntan por version = 2 y fallbackToDestructiveMigration: al cambiar schema, la BD se borra y recrea (aceptable en desarrollo/MVP)."
    ]
  },
  {
    id: 4,
    label: "Bloque 4",
    title: "Validaciones, RBAC y Seguridad DIRECTEMAR",
    duration: 150,
    icon: "🛡️",
    color: "#7A1A1A",
    guide: `Abre PlannerViewModel.validateForm() y ChecklistViewModel en Android Studio.

Sprint 8 — Validación Visual del Formulario:
• PlanFormState: data class inmutable con todos los campos + sus errores (locationError, workTypeError, etc.)
• validateForm(): 8 reglas de negocio (ubicación ≥3 chars, duración 5-180 min, supervisor asignado, etc.)
• La UI muestra isError y supportingText de forma reactiva sin ninguna lógica en el Composable.

Sprint 9 — Dotación DIRECTEMAR y Firma Automática:
• Supervisor: selectedSupervisor (UserRole.SUPERVISOR)
• Buzos: selectedDivers (List<User>) con InputChip removibles
• Buzo de Emergencia: selectedStandbyDiver (UserRole.BUZO_DE_EMERGENCIA)
• Firma automática: "\${loggedInUser.name} (\${loggedInUser.role.displayName()})" → NO hay caja de texto
• Declaración jurada: responsibilityAccepted obligatorio antes de confirmar

RBAC en HistoryViewModel: si el rol es BUZO, el combine filtra solo sus inmersiones asignadas.`,
    emulatorActions: [
      "Intentar guardar plan vacío → mostrar todos los errores de validación en rojo",
      "Agregar/eliminar buzos con InputChip en el formulario",
      "Abrir checklist → mostrar firma automática y checkbox de juramento"
    ],
    filesToOpen: [
      "app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt",
      "app/src/main/java/com/example/aquacheck/viewmodel/ChecklistViewModel.kt",
      "app/src/main/java/com/example/aquacheck/view/screens/ChecklistComponents.kt"
    ],
    defenseTips: [
      "Si preguntan por RBAC: Role-Based Access Control. AuthViewModel expone loggedInUser → AppNavigation adapta BottomNav y pantallas según el rol.",
      "Si preguntan por la declaración jurada: obligatoria por regulación DIRECTEMAR, bloquea el checklist si no se acepta, quedando registrada en ChecklistRecord.responsibilityAccepted.",
      "Si preguntan por InputChip: componente Material 3 para listas editables, permite eliminar buzos con el botón X integrado.",
      "Si preguntan por addDiver/removeDiver: mutan formState.selectedDivers de forma inmutable con copy()."
    ]
  },
  {
    id: 5,
    label: "Bloque 5",
    title: "Historial Reactivo, combine y Modal de Auditoría",
    duration: 150,
    icon: "🔍",
    color: "#5A3A7A",
    guide: `Abre HistoryViewModel.kt en Android Studio. Este es el bloque estrella del Sprint 10 (IE 2.2.2).

El operador combine de Kotlin Coroutines:
• Observa 4 flujos SIMULTÁNEAMENTE:
  1. repository.immersionPlanDao.getAll() → Flow<List<ImmersionPlan>>
  2. repository.checklistRecordDao.getAll() → Flow<List<ChecklistRecord>>
  3. _searchQuery (MutableStateFlow<String>)
  4. _selectedStatusFilter (MutableStateFlow<ImmersionStatus?>)
• Cuando CUALQUIERA emite → el lambda se reejecuta en memoria
• CERO SQL adicional → el filtrado es en RAM con .filter{}

En la UI (HistoryScreen.kt):
• SearchBar reactiva: onValueChange → viewModel.onSearchQueryChange(q)
• FilterChip: "Todas" (null), "Planificadas", "En Curso", "Finalizadas"
• Al tocar una tarjeta → selectEntryForDetail(entry) → coroutine carga las respuestas → _selectedDetail emite → HistoryDetailDialog se abre automáticamente`,
    emulatorActions: [
      "Navegar a Historial → mostrar lista de planes",
      "Escribir en la barra de búsqueda → ver filtrado en tiempo real",
      "Tocar un FilterChip de estado → combinación de filtros",
      "Tocar una tarjeta → abrir modal de auditoría completa"
    ],
    filesToOpen: [
      "app/src/main/java/com/example/aquacheck/viewmodel/HistoryViewModel.kt",
      "app/src/main/java/com/example/aquacheck/view/screens/HistoryScreen.kt",
      "app/src/main/java/com/example/aquacheck/view/screens/HistoryComponents.kt"
    ],
    defenseTips: [
      "Si preguntan por qué combine y no flatMapLatest: combine mantiene el último valor de TODOS los flows y recomputa cuando cualquiera cambia. flatMapLatest solo maneja 1 flow fuente.",
      "Si preguntan por SharingStarted.WhileSubscribed(5_000): el StateFlow se mantiene activo 5 segundos después de que la UI deje de observarlo (tolerancia a rotaciones de pantalla).",
      "Si preguntan por el modal de detalle: selectEntryForDetail() lanza una coroutine en viewModelScope que consulta checklistAnswerDao y emite a _selectedDetail. La UI observa selectedDetail con collectAsState().",
      "Si preguntan por HistoryEntry: modelo de presentación que agrupa ImmersionPlan + ChecklistRecord? (nullable si el chequeo aún no se realizó)."
    ]
  },
  {
    id: 6,
    label: "Bloque 6",
    title: "Optimizaciones de Arquitectura y Cierre",
    duration: 120,
    icon: "⚡",
    color: "#B8600A",
    guide: `Muestra el antes/después de los 5 puntos de optimización. Abre DashboardScreen.kt y DashboardMetricGrid.kt.

P1 — PlannerViewModel (-56 líneas): eliminación de getters huérfanos, setters obsoletos y overload de 7 parámetros.
P2 — ChecklistViewModel (-62 líneas): función inline updateDraft() eliminó boilerplate en 4 métodos.
P3 — Modularización SRP (-839 líneas en controladores): HistoryComponents.kt y ChecklistComponents.kt extraídos.
P4 — aquaTextFieldColors() (Theme.kt): centraliza 8-12 líneas de colors() repetidas en 5 pantallas.
P5 — DashboardMetricGrid (-106 líneas netas): cuadrante 2x2 declarativo reutilizable.

Resultado total: 4.280 → 2.139 líneas en controladores de pantalla = -50% de complejidad.

Para el cierre: "El MVP cumple al 100% con el D.S. N° 752, tiene 26 tests unitarios pasando y genera APK sin errores."`,
    emulatorActions: [
      "Mostrar Dashboard con el grid de métricas",
      "Navegar entre las pestañas del Bottom Navigation",
      "Mostrar Profile Screen con la credencial náutica"
    ],
    filesToOpen: [
      "app/src/main/java/com/example/aquacheck/view/components/DashboardMetricGrid.kt",
      "app/src/main/java/com/example/aquacheck/ui/theme/Theme.kt",
      "app/src/main/java/com/example/aquacheck/view/screens/DashboardScreen.kt"
    ],
    defenseTips: [
      "Si preguntan por aquaTextFieldColors(): @Composable fun en Theme.kt con defaults náuticos, devuelve OutlinedTextFieldColors. Las pantallas llaman la función y heredan el estilo.",
      "Si preguntan por inline fun updateDraft: función de orden superior inline, recibe el itemId y un lambda transform: (DraftAnswer) -> DraftAnswer. Muta el mapa de forma inmutable con .toMutableMap().also{}.",
      "Si preguntan por los tests: 26 tareas en testDebugUnitTest, todas BUILD SUCCESSFUL. Cubren PlannerViewModel.validateForm() principalmente.",
      "Si preguntan por DashboardCardData: data class simple con icon, label, value, color → DashboardMetricGrid recibe una lista y renderiza el 2x2 declarativamente."
    ]
  }
];

// ─── SECCIÓN 2: DIAGRAMA MVVM INTERACTIVO ─────────────────────────────────────

window.MVVM_LAYERS = [
  {
    id: "ui",
    label: "UI Layer",
    sublabel: "Jetpack Compose",
    color: "#1E4685",
    borderColor: "#4A90D9",
    description: "La capa de UI es 100% declarativa y reactiva. Los Composables NUNCA contienen lógica de negocio ni consultas a base de datos. Solo transforman State<T> en UI visible y emiten eventos al ViewModel.",
    principle: "Principio: La UI es una función pura del Estado. f(State) → UI",
    files: [
      { name: "LoginScreen.kt", desc: "499 líneas — Autenticación por rol, offuscación de contraseña, acceso directo por simulación." },
      { name: "DashboardScreen.kt", desc: "580 líneas — Vistas diferenciadas Buzo vs. Supervisor, DashboardMetricGrid 2x2." },
      { name: "PlannerScreen.kt + PlannerComponents.kt", desc: "226 + 784 líneas — Formulario con validación visual reactiva, InputChip de buzos." },
      { name: "ChecklistScreen.kt + ChecklistComponents.kt", desc: "407 + 490 líneas — Cámara nativa, firma automática, declaración jurada." },
      { name: "HistoryScreen.kt + HistoryComponents.kt", desc: "356 + 450 líneas — Búsqueda reactiva, FilterChip, HistoryDetailDialog." },
      { name: "ProfileScreen.kt", desc: "570 líneas — Credencial náutica, matrícula, métricas de desempeño." },
      { name: "AppNavigation.kt", desc: "549 líneas — NavHost, BottomNavigationBar con RBAC, ModalDrawer, rutas tipadas." }
    ],
    codeSnippet: `// ✅ CORRECTO: La UI observa el StateFlow y recompone
@Composable
fun PlannerScreen(viewModel: PlannerViewModel = viewModel()) {
    val formState by viewModel.formState.collectAsState()
    val plans     by viewModel.allPlans.collectAsState()

    // El botón solo EMITE un evento al ViewModel
    Button(onClick = { viewModel.saveNewPlan() }) {
        Text("Guardar Plan")
    }
}

// ❌ INCORRECTO: La UI NO debe hacer esto
fun PlannerScreen(...) {
    // NUNCA lógica de negocio aquí
    if (location.length < 3) error = "muy corto"  // ← MAL
    database.insert(plan) // ← PEOR
}`
  },
  {
    id: "viewmodel",
    label: "ViewModel Layer",
    sublabel: "StateFlow + Coroutines",
    color: "#0D5F8A",
    borderColor: "#2AACE2",
    description: "Los ViewModels son el cerebro de la app. Contienen toda la lógica de negocio, validación y orquestación. Exponen el estado mediante StateFlow (inmutable hacia la UI). Son sobrevivientes de rotaciones de pantalla.",
    principle: "Principio: Single Source of Truth. El ViewModel es el único que muta el estado.",
    files: [
      { name: "AuthViewModel.kt", desc: "loggedInUser: StateFlow<User?> — loginAs(), logout(). Sesión activa." },
      { name: "PlannerViewModel.kt", desc: "342 líneas — formState, allPlans, templates, allUsers. validateForm(): 8 reglas. saveNewPlan()." },
      { name: "ChecklistViewModel.kt", desc: "393 líneas — answers: StateFlow<Map<Int,DraftAnswer>>. updateDraft() inline. confirmChecklist()." },
      { name: "HistoryViewModel.kt", desc: "249 líneas — entries: StateFlow via combine(4 flows). selectedDetail. selectEntryForDetail()." },
      { name: "DashboardViewModel.kt", desc: "activePlans, plannedPlans, finishedPlans. Métricas agregadas del centro." }
    ],
    codeSnippet: `// PlannerViewModel.kt — Estado inmutable con MutableStateFlow privado
class PlannerViewModel(private val repository: AquaCheckRepository) : ViewModel() {

    // PRIVADO: solo el ViewModel puede mutar
    private val _formState = MutableStateFlow(PlanFormState())
    // PÚBLICO: la UI solo puede leer (asStateFlow = copia de solo lectura)
    val formState: StateFlow<PlanFormState> = _formState.asStateFlow()

    fun validateForm(): Boolean {
        val current = _formState.value
        val locError = if (current.location.trim().length < 3)
            "Debe indicar la jaula o sector (mínimo 3 caracteres)" else null
        // ... 7 reglas más ...
        _formState.value = current.copy(locationError = locError, ...)
        return !hasErrors
    }

    fun saveNewPlan(): Boolean {
        if (!validateForm()) return false
        viewModelScope.launch { // Coroutine en hilo IO
            repository.immersionPlanDao.insert(ImmersionPlan(...))
            _planSaved.value = true
        }
        return true
    }
}`
  },
  {
    id: "repository",
    label: "Repository Layer",
    sublabel: "Single Source of Truth",
    color: "#1A6B3A",
    borderColor: "#2ECC71",
    description: "El Repositorio es la única puerta de acceso a los datos. Abstrae el origen de los datos (Room en este caso) para que los ViewModels no conozcan los detalles de la persistencia. Podría cambiarse a Retrofit sin modificar ningún ViewModel.",
    principle: "Principio: Separation of Concerns. Los ViewModels no saben si los datos vienen de SQLite, red o caché.",
    files: [
      { name: "AquaCheckRepository.kt", desc: "Expone todos los DAOs directamente. Punto único de inyección de dependencias para los ViewModels." }
    ],
    codeSnippet: `// AquaCheckRepository.kt — Fuente única de verdad
class AquaCheckRepository(context: Context) {
    private val database = AquaCheckDatabase.getInstance(context)

    // Los ViewModels acceden a través del repositorio
    val immersionPlanDao : ImmersionPlanDao    = database.immersionPlanDao()
    val checklistRecordDao: ChecklistRecordDao = database.checklistRecordDao()
    val checklistAnswerDao: ChecklistAnswerDao = database.checklistAnswerDao()
    val templateDao       : TemplateDao        = database.templateDao()
    val templateItemDao   : TemplateItemDao    = database.templateItemDao()
    val userDao           : UserDao            = database.userDao()
}`
  },
  {
    id: "room",
    label: "Room / SQLite Layer",
    sublabel: "DAOs + Entities + TypeConverters",
    color: "#7A1A1A",
    borderColor: "#E74C3C",
    description: "Room es la capa de persistencia. Genera automáticamente el código SQL a partir de las anotaciones Kotlin (via KSP). Los DAOs exponen Flow<List<T>> para lecturas reactivas y suspend fun para escrituras one-shot.",
    principle: "Principio: Room garantiza type-safety. Los errores SQL se detectan en tiempo de compilación, no en producción.",
    files: [
      { name: "AquaCheckDatabase.kt", desc: "116 líneas — Singleton @Volatile + synchronized. @TypeConverters para enums → String." },
      { name: "entities/ (6 archivos)", desc: "User, Template, TemplateItem, ImmersionPlan, ChecklistRecord, ChecklistAnswer." },
      { name: "dao/ (6 archivos)", desc: "Flow<List<T>> para lecturas reactivas. suspend fun para insert/update." }
    ],
    codeSnippet: `// AquaCheckDatabase.kt — Patrón Singleton Thread-Safe
@Database(entities = [User::class, Template::class, TemplateItem::class,
    ImmersionPlan::class, ChecklistRecord::class, ChecklistAnswer::class],
    version = 2, exportSchema = false)
@TypeConverters(AquaCheckConverters::class)
abstract class AquaCheckDatabase : RoomDatabase() {
    abstract fun immersionPlanDao(): ImmersionPlanDao
    // ... 5 DAOs más ...

    companion object {
        @Volatile private var INSTANCE: AquaCheckDatabase? = null

        fun getInstance(context: Context): AquaCheckDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext,
                    AquaCheckDatabase::class.java, "aquacheck.db")
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
        }
    }
}

// TypeConverter: enum ↔ String para SQLite
class AquaCheckConverters {
    @TypeConverter fun fromUserRole(v: UserRole): String = v.name
    @TypeConverter fun toUserRole(v: String): UserRole = UserRole.valueOf(v)
    // ... 4 más para ImmersionLevel, Status, ChecklistType, AnswerStatus
}`
  }
];

// ─── VIAJE DEL DATO: "Guardar Plan" → SQLite → UI ─────────────────────────────

window.DATA_JOURNEY_STEPS = [
  {
    step: 1,
    layer: "UI",
    title: "Usuario toca el botón 'Guardar Plan'",
    code: `// PlannerComponents.kt
Button(
    onClick = { viewModel.saveNewPlan() },
    enabled = !formState.hasErrors
) { Text("Guardar Plan") }`,
    explanation: "El Composable solo emite el evento. No valida, no escribe en BD."
  },
  {
    step: 2,
    layer: "ViewModel",
    title: "PlannerViewModel.saveNewPlan() valida",
    code: `// PlannerViewModel.kt
fun saveNewPlan(): Boolean {
    if (!validateForm()) return false
    // validateForm() muta _formState con los errores → UI recompone
    viewModelScope.launch { ... }
    return true
}`,
    explanation: "validateForm() aplica las 8 reglas. Si hay errores, los escribe en formState y retorna false. La UI recompone mostrando los errores en rojo."
  },
  {
    step: 3,
    layer: "ViewModel",
    title: "Coroutine construye y envía el plan",
    code: `// PlannerViewModel.kt — dentro del launch{}
val diverIdsStr = validState.selectedDivers
    .joinToString(",") { it.id.toString() }

repository.immersionPlanDao.insert(
    ImmersionPlan(
        date        = scheduledDateTime,
        location    = validState.location.trim(),
        diverIds    = diverIdsStr, // "1,6"
        status      = ImmersionStatus.PLANIFICADA, ...
    )
)
_planSaved.value = true`,
    explanation: "La coroutine corre en hilo de IO (Room maneja el dispatcher). La UI sigue respondiendo mientras se escribe en SQLite."
  },
  {
    step: 4,
    layer: "Repository/DAO",
    title: "Room escribe en SQLite",
    code: `// ImmersionPlanDao.kt
@Dao interface ImmersionPlanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(plan: ImmersionPlan): Long

    @Query("SELECT * FROM immersion_plans ORDER BY id DESC")
    fun getAll(): Flow<List<ImmersionPlan>>
}`,
    explanation: "Room genera el SQL INSERT automáticamente. getAll() devuelve un Flow 'caliente' que emite cada vez que la tabla cambia."
  },
  {
    step: 5,
    layer: "Room → StateFlow",
    title: "Flow emite → StateFlow actualiza",
    code: `// PlannerViewModel.kt
val allPlans: StateFlow<List<ImmersionPlan>> =
    repository.immersionPlanDao.getAll()
        .stateIn(
            scope   = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )`,
    explanation: "stateIn() convierte el Flow<List<T>> de Room en un StateFlow<List<T>>. Cuando Room inserta, el Flow emite, el StateFlow actualiza, la UI recompone."
  },
  {
    step: 6,
    layer: "UI",
    title: "Composable recompone automáticamente",
    code: `// PlannerScreen.kt
@Composable fun PlannerScreen(viewModel: PlannerViewModel) {
    // Este 'by' hace que el Composable se suscriba al StateFlow
    val plans by viewModel.allPlans.collectAsState()

    LazyColumn {
        items(plans) { plan -> PlanCard(plan) }
    }
    // Cuando plans cambia → LazyColumn recompone solo las filas nuevas
}`,
    explanation: "collectAsState() convierte StateFlow en State<T> de Compose. Cuando el valor cambia, Compose recompone SOLO los Composables que leen ese State. Eficiencia máxima."
  }
];

// ─── SECCIÓN 3: ANATOMÍA ROOM ─────────────────────────────────────────────────

window.ROOM_ENTITIES = [
  {
    name: "User",
    table: "users",
    emoji: "👤",
    color: "#1E4685",
    fields: [
      { name: "id: Int", isPK: true, desc: "Primary Key autoincrement" },
      { name: "name: String", desc: "Nombre completo del personal de buceo" },
      { name: "password: String", desc: "Contraseña de acceso al sistema" },
      { name: "role: UserRole", desc: "Enum → TypeConverter → String en SQLite" }
    ],
    enums: ["BUZO", "BUZO_DE_EMERGENCIA", "SUPERVISOR", "JEFE_DE_CENTRO", "PREVENCIONISTA"],
    extensions: ["UserRole.displayName() → nombre legible en español", "UserRole.isDiver() → Boolean para RBAC"],
    fkRelations: "Sin FK → entidad raíz del sistema"
  },
  {
    name: "Template",
    table: "templates",
    emoji: "📋",
    color: "#0D5F8A",
    fields: [
      { name: "id: Int", isPK: true, desc: "Primary Key autoincrement" },
      { name: "title: String", desc: "Nombre de la plantilla (ej. 'Checklist Estándar DIRECTEMAR')" },
      { name: "difficultyLevel: String", desc: "Nivel de dificultad de la operación" },
      { name: "workType: String", desc: "Tipo de trabajo (Cosecha, Inspección, Mantenimiento)" }
    ],
    fkRelations: "Referenciada por TemplateItem.templateId y ImmersionPlan.templateId"
  },
  {
    name: "TemplateItem",
    table: "template_items",
    emoji: "❓",
    color: "#1A6B3A",
    fields: [
      { name: "id: Int", isPK: true, desc: "Primary Key autoincrement" },
      { name: "templateId: Int", desc: "FK → templates.id (CASCADE DELETE)" },
      { name: "questionText: String", desc: "Enunciado de la pregunta de seguridad" },
      { name: "requiresPhoto: Boolean", desc: "Si true, el ítem exige evidencia fotográfica obligatoria" }
    ],
    fkRelations: "templateId → templates.id (CASCADE DELETE)"
  },
  {
    name: "ImmersionPlan",
    table: "immersion_plans",
    emoji: "🤿",
    color: "#5A3A7A",
    fields: [
      { name: "id: Int", isPK: true, desc: "Primary Key autoincrement" },
      { name: "date: String", desc: "Fecha y hora programada 'dd/MM/yyyy HH:mm'" },
      { name: "location: String", desc: "Jaula/sector del centro de engorde" },
      { name: "workType: String", desc: "Tipo de faena submarina" },
      { name: "durationMinutes: Int", desc: "Duración segura (5-180 min)" },
      { name: "status: ImmersionStatus", desc: "PLANIFICADA | EN_CURSO | FINALIZADA" },
      { name: "supervisorId: Int?", desc: "FK nullable → users.id (SET NULL)" },
      { name: "diverIds: String", desc: "CSV de IDs: '1,6' → decisión deliberada vs. tabla M:N" },
      { name: "standbyDiverId: Int?", desc: "FK nullable → users.id del Buzo de Emergencia" },
      { name: "templateId: Int?", desc: "FK nullable → templates.id (SET NULL)" }
    ],
    fkRelations: "supervisorId, standbyDiverId → users.id | templateId → templates.id"
  },
  {
    name: "ChecklistRecord",
    table: "checklist_records",
    emoji: "✅",
    color: "#7A1A1A",
    fields: [
      { name: "id: Int", isPK: true, desc: "Primary Key autoincrement" },
      { name: "immersionPlanId: Int", desc: "FK → immersion_plans.id (CASCADE)" },
      { name: "diverId: Int", desc: "FK → users.id del buzo evaluado (CASCADE)" },
      { name: "supervisorId: Int", desc: "FK → users.id del supervisor firmante (CASCADE)" },
      { name: "type: ChecklistType", desc: "PRE | POST → TypeConverter → String" },
      { name: "timestamp: Long", desc: "Epoch millis del momento de firmado" },
      { name: "supervisorSignature: String", desc: "Generada automáticamente: 'Nombre (Rol)'" },
      { name: "diverSignature: String", desc: "Resuelto desde la BD por diverIds del plan" },
      { name: "responsibilityAccepted: Boolean", desc: "Declaración jurada DIRECTEMAR obligatoria" }
    ],
    fkRelations: "immersionPlanId → immersion_plans (CASCADE) | diverId, supervisorId → users (CASCADE)"
  },
  {
    name: "ChecklistAnswer",
    table: "checklist_answers",
    emoji: "📝",
    color: "#B8600A",
    fields: [
      { name: "id: Int", isPK: true, desc: "Primary Key autoincrement" },
      { name: "recordId: Int", desc: "FK → checklist_records.id (CASCADE)" },
      { name: "templateItemId: Int", desc: "FK → template_items.id (CASCADE)" },
      { name: "status: AnswerStatus", desc: "APROBADO | RECHAZADO | OBSERVACION" },
      { name: "mockImageUri: String?", desc: "URI de evidencia fotográfica (content:// o path)" },
      { name: "observation: String?", desc: "Justificación técnica si hay rechazo u observación" }
    ],
    fkRelations: "recordId → checklist_records (CASCADE) | templateItemId → template_items (CASCADE)"
  }
];

window.DAO_PATTERNS = [
  {
    name: "Lectura Reactiva",
    icon: "🔄",
    color: "#1A6B3A",
    description: "Flow<List<T>> — Room emite automáticamente cada vez que la tabla cambia. La UI siempre está sincronizada sin polling manual.",
    example: `@Query("SELECT * FROM immersion_plans ORDER BY id DESC")
fun getAll(): Flow<List<ImmersionPlan>>`
  },
  {
    name: "Escritura One-Shot",
    icon: "💾",
    color: "#1E4685",
    description: "suspend fun — Operación asíncrona no bloqueante. Debe llamarse desde una coroutine (viewModelScope.launch{}).",
    example: `@Insert(onConflict = OnConflictStrategy.REPLACE)
suspend fun insert(plan: ImmersionPlan): Long`
  },
  {
    name: "Consulta por ID (Reactiva)",
    icon: "🔍",
    color: "#5A3A7A",
    description: "Flow<T?> — Para observar un registro específico. Emite null si el registro es eliminado.",
    example: `@Query("SELECT * FROM immersion_plans WHERE id = :id")
fun getById(id: Int): Flow<ImmersionPlan?>`
  },
  {
    name: "Consulta por ID (One-Shot)",
    icon: "⚡",
    color: "#7A1A1A",
    description: "suspend fun — Para leer un solo registro sin reactividad. Retorna null si no existe.",
    example: `@Query("SELECT * FROM template_items WHERE id = :id")
suspend fun getById(id: Int): TemplateItem?`
  }
];

window.COMBINE_EXPLANATION = {
  title: "El operador combine en HistoryViewModel",
  subtitle: "Cómo StateFlow actualiza la lista ante acciones del usuario (IE 2.2.2)",
  flows: [
    { label: "immersionPlanDao.getAll()", type: "Flow<List<Plan>>", origin: "Room SQLite (reactivo)" },
    { label: "checklistRecordDao.getAll()", type: "Flow<List<Record>>", origin: "Room SQLite (reactivo)" },
    { label: "_searchQuery", type: "MutableStateFlow<String>", origin: "Usuario escribe en SearchBar" },
    { label: "_selectedStatusFilter", type: "MutableStateFlow<ImmersionStatus?>", origin: "Usuario toca FilterChip" }
  ],
  code: `val entries: StateFlow<List<HistoryEntry>> = combine(
    repository.immersionPlanDao.getAll(),      // Flow 1
    repository.checklistRecordDao.getAll(),    // Flow 2
    _searchQuery,                              // Flow 3
    _selectedStatusFilter                      // Flow 4
) { plans, records, query, statusFilter ->
    // Este lambda se ejecuta cuando CUALQUIER flow emite
    plans.mapNotNull { plan ->
        val latestRecord = records.filter { it.immersionPlanId == plan.id }
                                  .maxByOrNull { it.timestamp }
        // 1. RBAC: Buzo solo ve SUS inmersiones
        if (isDiver && !isAssigned(plan, latestRecord)) return@mapNotNull null
        // 2. Filtro por estado
        if (statusFilter != null && plan.status != statusFilter) return@mapNotNull null
        // 3. Filtro por texto (búsqueda en memoria, cero SQL)
        if (!matchesQuery(plan, latestRecord, query)) return@mapNotNull null
        HistoryEntry(plan = plan, record = latestRecord)
    }
}.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())`
};
