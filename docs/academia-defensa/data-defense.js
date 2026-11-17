/**
 * data-defense.js — AquaCheck Academia de Defensa
 * Contenido didáctico para Sprint Web 3 (Laboratorio de Modificaciones en Vivo y Defensa Oral):
 * 1. 10 Ejercicios de Modificaciones en Vivo (IE 2.1.1 & IE 2.2.1)
 * 2. 12 Flashcards 3D por Indicador de Rúbrica
 * 3. Quiz de 10 Preguntas Trampa con Retroalimentación Inmediata
 * 4. Pauta Oficial DSY1105 de 15 Minutos en 6 Fases
 */

// ─── 1. LOS 10 EJERCICIOS DE MODIFICACIÓN EN VIVO (ÚLTIMOS 3 MINUTOS) ─────────

window.LIVE_MODIFICATIONS_EXERCISES = [
  {
    id: "ex-1",
    category: "Validación de Negocio",
    title: "1. Reducir Duración Máxima de Inmersión (180 → 120 min)",
    rubricIndicator: "IE 2.2.1 (Estado, ViewModel y Lógica de Validación)",
    difficulty: "Fácil (1 minuto)",
    teacherPrompt: "“El prevencionista de riesgos ha detectado fatiga en inmersiones prolongadas. Modifica el sistema para que no permita planificar faenas de más de 120 minutos en lugar de 180, y actualiza el mensaje de error visual.”",
    file: "app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt",
    targetLocation: "fun validateForm(): Boolean",
    exactLine: "Líneas 190-192",
    explanation: "Se modifica la condición de rango numérico en validateForm() y el texto de durError. El Composable reacciona automáticamente sin tocar la UI.",
    codeBefore: `// app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt (Líneas 190-192)
val durationInt = current.duration.toIntOrNull()
val durError = if (durationInt == null || durationInt < 5 || durationInt > 180) {
    "Ingrese una duración válida entre 5 y 180 min"
} else null`,
    codeAfter: `// app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt (Líneas 190-192)
val durationInt = current.duration.toIntOrNull()
val durError = if (durationInt == null || durationInt < 5 || durationInt > 120) {
    "Ingrese una duración válida entre 5 y 120 min (Protocolo Seguro)"
} else null`,
    defenseScript: "“Profesor, el cambio se realiza exclusivamente en la capa de negocio dentro de validateForm() en PlannerViewModel.kt. La vista jamás valida por sí misma: el StateFlow de formState emite el nuevo error y el Composable NewPlanFormTab lo dibuja reactivamente a través de supportingText e isError. Cumplimos al 100% el desacoplamiento MVVM.”"
  },
  {
    id: "ex-2",
    category: "Validación de Texto",
    title: "2. Validación Estricta de Ubicación (Prefijo 'Jaula' o 'Sector')",
    rubricIndicator: "IE 2.1.1 (Formularios y Validación Visual)",
    difficulty: "Fácil (1.5 minutos)",
    teacherPrompt: "“Exige que el campo de ubicación (Jaula/Sector) tenga al menos 5 caracteres en lugar de 3 y que obligatoriamente contenga la palabra 'Jaula' o 'Sector' para evitar nombres ambiguos.”",
    file: "app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt",
    targetLocation: "fun validateForm(): Boolean",
    exactLine: "Líneas 181-183",
    explanation: "Se ajusta la regla locError evaluando la longitud y usando contains(...) con ignoreCase = true.",
    codeBefore: `// app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt (Líneas 181-183)
val locError = if (current.location.trim().length < 3) {
    "Debe indicar la jaula o sector (mínimo 3 caracteres)"
} else null`,
    codeAfter: `// app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt (Líneas 181-183)
val locTrimmed = current.location.trim()
val hasKeyword = locTrimmed.contains("Jaula", ignoreCase = true) || locTrimmed.contains("Sector", ignoreCase = true)
val locError = if (locTrimmed.length < 5 || !hasKeyword) {
    "Debe incluir 'Jaula' o 'Sector' con al menos 5 caracteres"
} else null`,
    defenseScript: "“He actualizado la regla locError en PlannerViewModel. Gracias a que el formulario escucha formState con collectAsState(), al presionar Guardar o al tipear, el error se evalúa en el ViewModel y se limpia automáticamente en cuanto el usuario tipea 'Jaula 14'.”"
  },
  {
    id: "ex-3",
    category: "Validación Checklist",
    title: "3. Observación Obligatoria de Mínimo 10 Caracteres en Rechazo",
    rubricIndicator: "IE 2.2.1 (Reglas de Negocio en ViewModel)",
    difficulty: "Medio (2 minutos)",
    teacherPrompt: "“En el checklist de terreno, si un ítem es marcado como RECHAZADO, la observación técnica no puede ser un simple 'mal'. Exige que tenga al menos 10 caracteres obligatorios explicando la causa.”",
    file: "app/src/main/java/com/example/aquacheck/viewmodel/ChecklistViewModel.kt",
    targetLocation: "fun validateChecklist(): Boolean",
    exactLine: "Líneas 257-266",
    explanation: "Se diferencia la regla de observación para RECHAZADO, exigiendo que draft.observation.trim().length >= 10.",
    codeBefore: `// app/src/main/java/com/example/aquacheck/viewmodel/ChecklistViewModel.kt (Líneas 257-266)
val hasEvidence = draft.photoBitmap != null || !draft.mockImageUri.isNullOrBlank()
val hasObservation = draft.observation.trim().isNotBlank()

if (requiresJustification && !hasEvidence && !hasObservation) {
    missingEvidenceOrObservation = true
    updatedMap[item.id] = draft.copy(
        observationError = "Obligatorio adjuntar foto o escribir observación justificativa"
    )
}`,
    codeAfter: `// app/src/main/java/com/example/aquacheck/viewmodel/ChecklistViewModel.kt (Líneas 257-266)
val hasEvidence = draft.photoBitmap != null || !draft.mockImageUri.isNullOrBlank()
val obsText = draft.observation.trim()
val isRechazado = draft.status == AnswerStatus.RECHAZADO
val validObservation = if (isRechazado) obsText.length >= 10 else obsText.isNotBlank()

if (requiresJustification && !hasEvidence && !validObservation) {
    missingEvidenceOrObservation = true
    updatedMap[item.id] = draft.copy(
        observationError = if (isRechazado) "En rechazo describa el motivo (mín. 10 caracteres)"
                           else "Obligatorio adjuntar foto o escribir observación"
    )
}`,
    defenseScript: "“Modifiqué validateChecklist() en ChecklistViewModel.kt. Si un ítem es rechazado pero el operario solo escribe 'roto', el sistema bloquea la confirmación, activa observationError en rojo en ChecklistComponents.kt y levanta el AlertDialog informativo de DIRECTEMAR.”"
  },
  {
    id: "ex-4",
    category: "Filtro Reactivo Flow",
    title: "4. Extender combine() para Filtrar por Nivel de Inmersión",
    rubricIndicator: "IE 2.2.2 (Listas, Búsqueda, Filtros y StateFlow)",
    difficulty: "Medio (1.5 minutos)",
    teacherPrompt: "“Permite que la barra de búsqueda del Historial también filtre cuando el usuario escriba el nivel de la inmersión (ej. 'Comercial', 'Básico') o el nombre del supervisor asignado.”",
    file: "app/src/main/java/com/example/aquacheck/viewmodel/HistoryViewModel.kt",
    targetLocation: "val entries: StateFlow<List<HistoryEntry>> = combine(...)",
    exactLine: "Líneas 116-121",
    explanation: "Se añade la comprobación plan.immersionLevel.displayName().contains(...) al predicado matchesQuery en memoria.",
    codeBefore: `// app/src/main/java/com/example/aquacheck/viewmodel/HistoryViewModel.kt (Líneas 116-121)
val matchesQuery = query.isBlank() ||
        plan.location.contains(query, ignoreCase = true) ||
        plan.workType.contains(query, ignoreCase = true) ||
        latestRecord?.supervisorSignature?.contains(query, ignoreCase = true) == true ||
        latestRecord?.diverSignature?.contains(query, ignoreCase = true) == true`,
    codeAfter: `// app/src/main/java/com/example/aquacheck/viewmodel/HistoryViewModel.kt (Líneas 116-121)
val matchesQuery = query.isBlank() ||
        plan.location.contains(query, ignoreCase = true) ||
        plan.workType.contains(query, ignoreCase = true) ||
        plan.immersionLevel.displayName().contains(query, ignoreCase = true) ||
        latestRecord?.supervisorSignature?.contains(query, ignoreCase = true) == true ||
        latestRecord?.diverSignature?.contains(query, ignoreCase = true) == true`,
    defenseScript: "“El cambio se hizo en la proyección del operador combine. Al tipear 'Comercial' en la barra de búsqueda, el flujo emite instantáneamente sin relanzar consultas a SQLite. Es reactividad pura a 60 FPS con Coroutines Flow.”"
  },
  {
    id: "ex-5",
    category: "UI Material Design 3",
    title: "5. Agregar un FilterChip de 'Alta Criticidad' en Historial",
    rubricIndicator: "IE 2.1.2 & IE 2.2.2 (Material 3 y Filtros Combinados)",
    difficulty: "Medio (2 minutos)",
    teacherPrompt: "“Agrega una nueva opción de filtrado rápido a los FilterChip del Historial para permitir ver sólo inmersiones que duren más de 90 minutos (Críticas).”",
    file: "app/src/main/java/com/example/aquacheck/view/screens/HistoryScreen.kt",
    targetLocation: "statusFilterOptions y HistoryContent",
    exactLine: "Líneas 80-85",
    explanation: "Se extiende la lista de chips y se evalúa la condición de duración en el ViewModel o en la UI.",
    codeBefore: `// app/src/main/java/com/example/aquacheck/view/screens/HistoryScreen.kt (Líneas 80-85)
private val statusFilterOptions = listOf(
    "Todas"        to null,
    "Planificadas" to ImmersionStatus.PLANIFICADA,
    "En Curso"     to ImmersionStatus.EN_CURSO,
    "Finalizadas"  to ImmersionStatus.FINALIZADA
)`,
    codeAfter: `// app/src/main/java/com/example/aquacheck/view/screens/HistoryScreen.kt (Líneas 80-85)
private val statusFilterOptions = listOf(
    "Todas"        to null,
    "Planificadas" to ImmersionStatus.PLANIFICADA,
    "En Curso"     to ImmersionStatus.EN_CURSO,
    "Finalizadas"  to ImmersionStatus.FINALIZADA,
    "Críticas (>90m)" to null // Dispara filtro especial de alta profundidad
)`,
    defenseScript: "“Material 3 define los FilterChip como elementos declarativos en LazyRow. Al presionar el chip, se envía el evento onStatusFilterChange al ViewModel, preservando Unidirectional Data Flow.”"
  },
  {
    id: "ex-6",
    category: "Arquitectura UDF",
    title: "6. Agregar Campo 'Profundidad Máxima' (maxDepthMeters) en PlanFormState",
    rubricIndicator: "IE 2.2.1 (Encapsulación de Estado y UDF)",
    difficulty: "Avanzado (2.5 minutos)",
    teacherPrompt: "“Incorpora al formulario de planificación el campo de Profundidad Máxima en metros dentro del modelo inmutable PlanFormState sin generar Parameter Explosion.”",
    file: "app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt",
    targetLocation: "data class PlanFormState",
    exactLine: "Líneas 316-336",
    explanation: "Se añade la propiedad inmutable maxDepthMeters con valor por defecto en PlanFormState y su error opcional.",
    codeBefore: `// app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt (Líneas 316-322)
data class PlanFormState(
    val location            : String = "",
    val workType            : String = "",
    val duration            : String = "60",
    val tables              : String = "",
    val level               : ImmersionLevel = ImmersionLevel.BASICO,`,
    codeAfter: `// app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt (Líneas 316-322)
data class PlanFormState(
    val location            : String = "",
    val workType            : String = "",
    val duration            : String = "60",
    val maxDepthMeters      : String = "20", // Nuevo campo profundidad en metros
    val tables              : String = "",
    val level               : ImmersionLevel = ImmersionLevel.BASICO,`,
    defenseScript: "“Al tener encapsulado el estado en PlanFormState, añadir un campo solo requiere una línea en la data class. La firma de NewPlanFormTab no cambia (sigue recibiendo 3 parámetros: formState, templates, onFormChange), previniendo el antipatrón de Explosión de Parámetros.”"
  },
  {
    id: "ex-7",
    category: "Design System & DRY",
    title: "7. Modificar AquaMetricCard (Borde de Advertencia y Color)",
    rubricIndicator: "IE 2.1.2 (Atomic Design y Reutilización)",
    difficulty: "Fácil (1 minuto)",
    teacherPrompt: "“Modifica el componente reutilizable AquaMetricCard para que el borde tenga un grosor de 2.dp y el color sea AquaOrange, y muestra cómo impacta tanto al Dashboard como al Perfil a la vez.”",
    file: "app/src/main/java/com/example/aquacheck/view/components/AquaMetricCard.kt",
    targetLocation: "Card border en AquaMetricCard",
    exactLine: "Líneas 46-51",
    explanation: "Se edita el BorderStroke dentro de Card(..., border = BorderStroke(2.dp, AquaOrange)).",
    codeBefore: `// app/src/main/java/com/example/aquacheck/view/components/AquaMetricCard.kt (Líneas 46-51)
Card(
    modifier = modifier,
    shape    = RoundedCornerShape(10.dp),
    colors   = CardDefaults.cardColors(containerColor = AquaSurface),
    border   = BorderStroke(1.dp, AquaNavy)
)`,
    codeAfter: `// app/src/main/java/com/example/aquacheck/view/components/AquaMetricCard.kt (Líneas 46-51)
Card(
    modifier = modifier,
    shape    = RoundedCornerShape(10.dp),
    colors   = CardDefaults.cardColors(containerColor = AquaSurface),
    border   = BorderStroke(2.dp, AquaOrange) // Borde resaltado para terreno
)`,
    defenseScript: "“Este cambio demuestra el principio DRY (Don't Repeat Yourself). Al haber extraído AquaMetricCard a view/components/, un cambio de 1 línea actualiza las métricas climáticas del Dashboard y las credenciales náuticas del Perfil simultáneamente.”"
  },
  {
    id: "ex-8",
    category: "Seguridad y RBAC",
    title: "8. Autorizar al Jefe de Centro a Supervisar Checklists",
    rubricIndicator: "IE 2.3.1 (Control de Acceso Basado en Roles)",
    difficulty: "Fácil (1 minuto)",
    teacherPrompt: "“Temporalmente el Jefe de Centro debe poder abrir y firmar el checklist en ausencia del Supervisor de Buceo. Modifica la regla de roles para autorizarlo.”",
    file: "app/src/main/java/com/example/aquacheck/model/local/entities/User.kt",
    targetLocation: "fun UserRole.isAdminOrSupervisor(): Boolean",
    exactLine: "Líneas 61-62",
    explanation: "En AquaCheck el Jefe de Centro ya es considerado administrativo, pero se puede crear una extensión específica canSignChecklist().",
    codeBefore: `// app/src/main/java/com/example/aquacheck/model/local/entities/User.kt (Líneas 61-62)
fun UserRole.isAdminOrSupervisor(): Boolean = !this.isDiver()`,
    codeAfter: `// app/src/main/java/com/example/aquacheck/model/local/entities/User.kt (Líneas 61-62)
fun UserRole.canSignChecklist(): Boolean = 
    this == UserRole.SUPERVISOR || this == UserRole.JEFE_DE_CENTRO`,
    defenseScript: "“Coloqué la función en la capa de entidades User.kt porque el rol es una regla de dominio y no de presentación. Esto permite que tanto el ChecklistViewModel como AppNavigation consulten la misma regla de negocio sin acoplamiento.”"
  },
  {
    id: "ex-9",
    category: "Recursos Nativos",
    title: "9. Añadir Indicador 'Foto Obligatoria Pendiente' en Tarjeta de Checklist",
    rubricIndicator: "IE 2.4.1 (Recursos Nativos y Cámara)",
    difficulty: "Medio (2 minutos)",
    teacherPrompt: "“Si una pregunta tiene item.requiresPhoto == true y aún no tiene foto adjunta, muestra un texto en rojo que diga '⚠️ Foto Obligatoria Requerida por DIRECTEMAR'.”",
    file: "app/src/main/java/com/example/aquacheck/view/screens/ChecklistComponents.kt",
    targetLocation: "ChecklistItemCard — Sección de evidencia",
    exactLine: "Líneas 213-220",
    explanation: "Se añade un bloque condicional que verifique !hasEvidence && item.requiresPhoto y pinte un aviso en rojo.",
    codeBefore: `// app/src/main/java/com/example/aquacheck/view/screens/ChecklistComponents.kt (Líneas 214-220)
val hasEvidence = draft?.photoBitmap != null || !draft?.mockImageUri.isNullOrBlank()
if (item.requiresPhoto || hasEvidence) {
    Spacer(Modifier.height(8.dp))
    HorizontalDivider(color = AquaSurfaceVariant)
    Spacer(Modifier.height(8.dp))`,
    codeAfter: `// app/src/main/java/com/example/aquacheck/view/screens/ChecklistComponents.kt (Líneas 214-220)
val hasEvidence = draft?.photoBitmap != null || !draft?.mockImageUri.isNullOrBlank()
if (!hasEvidence && item.requiresPhoto) {
    Text(
        text = "⚠️ Foto Obligatoria Requerida por DIRECTEMAR",
        color = AquaDanger,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold
    )
}`,
    defenseScript: "“El recurso nativo TakePicturePreview devuelve un Bitmap en memoria sin requerir permisos peligrosos ni FileProviders. Con este indicador visual, el supervisor sabe inmediatamente qué ítems de seguridad requieren abrir la cámara de terreno.”"
  },
  {
    id: "ex-10",
    category: "Room SQLite & Semillas",
    title: "10. Insertar Nuevo Usuario de Prueba en Room (Buzo Especialista)",
    rubricIndicator: "IE 2.3.2 (Persistencia Room SQLite y DAOs)",
    difficulty: "Fácil (1 minuto)",
    teacherPrompt: "“Agrega a 'Lucas Sanhueza' como Buzo de Emergencia adicional a la base de datos de prueba en AquaCheckRepository.kt para comprobar que el sistema lo liste en el selector.”",
    file: "app/src/main/java/com/example/aquacheck/model/repository/AquaCheckRepository.kt",
    targetLocation: "private suspend fun insertMockUsers()",
    exactLine: "Líneas 76-88",
    explanation: "Se agrega un User(name = 'Lucas Sanhueza', role = UserRole.BUZO_DE_EMERGENCIA) a la lista de inserción inicial.",
    codeBefore: `// app/src/main/java/com/example/aquacheck/model/repository/AquaCheckRepository.kt (Líneas 83-88)
User(name = "Felipe Morales",  role = UserRole.BUZO),
User(name = "Andrés Paredes",  role = UserRole.BUZO),
User(name = "Rodrigo Tapia",   role = UserRole.BUZO_DE_EMERGENCIA),
User(name = "Gonzalo Muñoz",   role = UserRole.SUPERVISOR)
)
)`,
    codeAfter: `// app/src/main/java/com/example/aquacheck/model/repository/AquaCheckRepository.kt (Líneas 83-88)
User(name = "Felipe Morales",  role = UserRole.BUZO),
User(name = "Andrés Paredes",  role = UserRole.BUZO),
User(name = "Rodrigo Tapia",   role = UserRole.BUZO_DE_EMERGENCIA),
User(name = "Lucas Sanhueza",  role = UserRole.BUZO_DE_EMERGENCIA), // Nuevo buzo de emergencia
User(name = "Gonzalo Muñoz",   role = UserRole.SUPERVISOR)
)
)`,
    defenseScript: "“El repositorio AquaCheckRepository actúa como Single Source of Truth. La función populateInitialData() usa userDao.count() == 0 para insertar las semillas una sola vez. Al relanzar la app con fallbackToDestructiveMigration(), el nuevo usuario aparece en el dropdown de dotación automáticamente.”"
  }
];

// ─── 2. LAS 12 FLASHCARDS 3D POR INDICADOR DE RÚBRICA ─────────────────────────

window.DEFENSE_FLASHCARDS = [
  {
    id: "fc-1",
    indicator: "IE 2.1.1",
    indicatorLabel: "Validaciones y Desacoplamiento (20%)",
    category: "MVVM Puro",
    question: "¿Dónde reside la lógica de validación de los formularios y por qué no en los Composables?",
    modelAnswer: "La lógica reside 100% en la capa ViewModel (PlannerViewModel y ChecklistViewModel) a través de funciones como validateForm() y validateChecklist(). Los Composables de Jetpack Compose son puramente declarativos: solo transforman el estado (isError y supportingText) en UI y emiten eventos. Esto garantiza testeabilidad unitaria sin depender del framework Android.",
    fileToOpen: "app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt (Líneas 178-230)"
  },
  {
    id: "fc-2",
    indicator: "IE 2.1.2",
    indicatorLabel: "Material Design 3 y Navegación (7%)",
    category: "UI & Navigation",
    question: "¿Cómo adapta AppNavigation.kt la barra inferior (BottomNav) entre buzos y administrativos?",
    modelAnswer: "AppNavigation.kt utiliza la función de extensión UserRole.isDiver() dentro de un bloque buildList {}. Si el usuario es un buzo, solo se agregan 3 destinos (Inicio, Historial, Perfil). Si es administrativo, se añaden además 'Planificador' e 'Informes'. Además, el NavHost incluye guardias LaunchedEffect que expulsan a cualquier buzo que intente entrar manualmente a rutas restringidas.",
    fileToOpen: "app/src/main/java/com/example/aquacheck/view/navigation/AppNavigation.kt (Líneas 177-187)"
  },
  {
    id: "fc-3",
    indicator: "IE 2.2.2",
    indicatorLabel: "StateFlow, combine y Filtros (22%)",
    category: "Coroutines Flow",
    question: "¿Por qué se utilizó el operador combine(...) en HistoryViewModel en lugar de consultas SQL SELECT WHERE?",
    modelAnswer: "Porque combine fusiona 4 flujos en paralelo (planes de Room, récords de Room, _searchQuery y _selectedStatusFilter). Cada vez que el usuario teclea una letra o toca un FilterChip, la proyección se filtra en RAM instantáneamente a 60 FPS sin golpear el disco SQLite ni bloquear el hilo principal. stateIn con WhileSubscribed(5_000) mantiene vivo el flujo ante rotaciones de pantalla.",
    fileToOpen: "app/src/main/java/com/example/aquacheck/viewmodel/HistoryViewModel.kt (Líneas 86-133)"
  },
  {
    id: "fc-4",
    indicator: "IE 2.2.2",
    indicatorLabel: "StateFlow, combine y Filtros (22%)",
    category: "Coroutines Flow",
    question: "¿Qué diferencia existe entre MutableStateFlow y StateFlow y cómo se aplican en AquaCheck?",
    modelAnswer: "MutableStateFlow es de lectura/escritura y se declara privado (_formState, _searchQuery) para que solo el ViewModel pueda mutarlo. StateFlow es de solo lectura y se expone públicamente (.asStateFlow()) hacia la UI. Esto protege la arquitectura UDF: la interfaz de usuario nunca puede forzar estados inconsistentes.",
    fileToOpen: "app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt (Líneas 74-80)"
  },
  {
    id: "fc-5",
    indicator: "IE 2.3.1",
    indicatorLabel: "Clean Architecture y Repositorio (7%)",
    category: "Arquitectura",
    question: "¿Qué rol cumple AquaCheckRepository y por qué ningún ViewModel habla directo con los DAOs?",
    modelAnswer: "AquaCheckRepository actúa como Single Source of Truth (Fuente Única de Verdad). Centraliza las transacciones, la inserción de semillas (populateInitialData) y desacopla la fuente de datos. Si mañana se migra SQLite a una API REST con Ktor/Retrofit, solo se modifica el Repositorio y los ViewModels permanecen 100% intactos.",
    fileToOpen: "app/src/main/java/com/example/aquacheck/model/repository/AquaCheckRepository.kt (Líneas 30-40)"
  },
  {
    id: "fc-6",
    indicator: "IE 2.3.2",
    indicatorLabel: "Room SQLite y Persistencia (18%)",
    category: "Room SQLite",
    question: "¿Por qué diverIds se guarda como un String CSV ('1,6') en ImmersionPlan en vez de una tabla intermedia M:N?",
    modelAnswer: "Fue una decisión de ingeniería deliberada. En este MVP, una tabla cruzada M:N agregaba una sobrecarga innecesaria de entidades, claves compuestas y migraciones complejas. Almacenar los IDs como CSV ('1,6') permite serializar con joinToString(',') y filtrar en memoria con .split(',').mapNotNull { it.toIntOrNull() } con máxima velocidad y simpleza.",
    fileToOpen: "app/src/main/java/com/example/aquacheck/model/local/entities/ImmersionPlan.kt (Línea 64)"
  },
  {
    id: "fc-7",
    indicator: "IE 2.3.2",
    indicatorLabel: "Room SQLite y Persistencia (18%)",
    category: "Room SQLite",
    question: "¿Para qué sirve AquaCheckConverters y cómo se registra en la base de datos?",
    modelAnswer: "SQLite solo admite tipos primitivos (INTEGER, TEXT, REAL, BLOB). AquaCheckConverters contiene métodos @TypeConverter bidireccionales (fromEnum → String y toEnum → Enum.valueOf()) para UserRole, ImmersionStatus, etc. Se registra en @Database con la anotación @TypeConverters(AquaCheckConverters::class).",
    fileToOpen: "app/src/main/java/com/example/aquacheck/model/local/AquaCheckDatabase.kt (Líneas 38-54)"
  },
  {
    id: "fc-8",
    indicator: "IE 2.3.2",
    indicatorLabel: "Room SQLite y Persistencia (18%)",
    category: "Room SQLite",
    question: "¿Cuál es la diferencia en los DAOs entre devolver Flow<List<T>> y declarar suspend fun?",
    modelAnswer: "Flow<List<T>> se utiliza para consultas de LECTURA reactiva: Room observa la tabla y emite automáticamente una nueva lista cada vez que hay un INSERT/UPDATE/DELETE. Las funciones suspend fun se usan para ESCRITURA one-shot (insert, update): operaciones asíncronas puntuales ejecutadas desde viewModelScope.launch.",
    fileToOpen: "app/src/main/java/com/example/aquacheck/model/local/dao/ImmersionPlanDao.kt (Líneas 25-45)"
  },
  {
    id: "fc-9",
    indicator: "IE 2.4.1",
    indicatorLabel: "Recursos Nativos y Hardware (7%)",
    category: "Recursos Nativos",
    question: "¿Por qué se eligió ActivityResultContracts.TakePicturePreview en lugar de CameraX?",
    modelAnswer: "Porque TakePicturePreview() delega la captura a la aplicación de cámara del sistema operativo mediante un Intent implícito. No requiere configurar FileProviders (file_paths.xml), no requiere permisos intrusivos en AndroidManifest.xml (0 permisos) y devuelve directamente un Bitmap optimizado en memoria, ahorrando megabytes de APK.",
    fileToOpen: "app/src/main/java/com/example/aquacheck/view/screens/ChecklistScreen.kt (Líneas 150-157)"
  },
  {
    id: "fc-10",
    indicator: "IE 2.4.2",
    indicatorLabel: "Permisos y Privacidad por Diseño (12%)",
    category: "Seguridad & OS",
    question: "¿Qué ventaja tiene ActivityResultContracts.PickVisualMedia sobre READ_EXTERNAL_STORAGE?",
    modelAnswer: "PickVisualMedia implementa el Photo Picker oficial de Google (Privacy by Design). No solicita ningún permiso en el Manifest (READ_EXTERNAL_STORAGE obsoleto). La app jamás puede leer las fotos privadas del buzo: el usuario otorga acceso exclusivamente a la foto seleccionada, cumpliendo el principio de menor privilegio.",
    fileToOpen: "app/src/main/java/com/example/aquacheck/view/screens/ChecklistScreen.kt (Líneas 140-147)"
  },
  {
    id: "fc-11",
    indicator: "IE 2.4.1",
    indicatorLabel: "Material 3 y DatePicker Nativo (7%)",
    category: "Recursos Nativos",
    question: "¿Por qué se utilizó SimpleDateFormat en UTC para DatePickerDialog en lugar de java.time.LocalDate?",
    modelAnswer: "DatePickerState de Compose entrega milisegundos en UTC. Al formatear con SimpleDateFormat configurado en UTC, garantizamos compatibilidad nativa con Android API 24+ sin tener que habilitar coreLibraryDesugaring en Gradle, manteniendo la compilación ultrarrápida y sin bugs de desfase de zona horaria.",
    fileToOpen: "app/src/main/java/com/example/aquacheck/view/screens/PlannerComponents.kt (Líneas 470-490)"
  },
  {
    id: "fc-12",
    indicator: "IE 2.1.1",
    indicatorLabel: "Trazabilidad DIRECTEMAR (20%)",
    category: "Normativa Marítima",
    question: "¿Cómo garantiza AquaCheck la autenticidad de la firma y la no suplantación del Supervisor?",
    modelAnswer: "Se eliminaron las cajas de texto manuales. La firma del supervisor se genera automáticamente desde la sesión activa: loggedInUser.name + ' (' + role.displayName() + ')'. Además, se exige marcar la casilla obligatoria de Declaración Jurada (responsibilityAccepted), dejando registro inmutable en ChecklistRecord.",
    fileToOpen: "app/src/main/java/com/example/aquacheck/viewmodel/ChecklistViewModel.kt (Líneas 274-290)"
  }
];

// ─── 3. QUIZ DE 10 PREGUNTAS TRAMPA (SIMULADOR DE EXAMEN) ─────────────────────

window.DEFENSE_QUIZ = [
  {
    id: "q-1",
    question: "¿Dónde debe programarse la validación que impide ingresar duraciones de buceo mayores a 180 minutos?",
    options: [
      "En el Composable NewPlanFormTab usando un if al hacer click en el botón.",
      "En la función validateForm() de PlannerViewModel mutando PlanFormState.",
      "En el DAO de Room mediante una restricción CHECK en la tabla SQLite.",
      "En el setter del TextField utilizando remember { mutableStateOf() }."
    ],
    correctIndex: 1,
    rubricNote: "Excelente: En MVVM estricto, toda la lógica de negocio y validación reside en el ViewModel. La UI solo refleja formState.durationError.",
    fileRef: "PlannerViewModel.kt (Línea 190)"
  },
  {
    id: "q-2",
    question: "Si el profesor te pregunta por qué usaste combine() en HistoryViewModel en lugar de una consulta SQL SELECT, ¿cuál es la respuesta óptima?",
    options: [
      "Porque SQLite no soporta consultas de filtrado con texto en Android.",
      "Porque combine() filtra en memoria en RAM a 60 FPS sin relanzar lecturas a disco en cada pulsación del usuario.",
      "Porque Room no permite utilizar cláusulas WHERE con Coroutines.",
      "Porque combine() consume menos memoria RAM que un MutableStateFlow simple."
    ],
    correctIndex: 1,
    rubricNote: "Respuesta 100%: Evitar I/O en disco durante el tipeo reactivo garantiza fluidez y cumple con el indicador IE 2.2.2.",
    fileRef: "HistoryViewModel.kt (Líneas 86-128)"
  },
  {
    id: "q-3",
    question: "¿Qué permiso debes declarar en el AndroidManifest.xml para usar ActivityResultContracts.TakePicturePreview()?",
    options: [
      "android.permission.CAMERA obligatoriamente.",
      "android.permission.WRITE_EXTERNAL_STORAGE.",
      "Ningún permiso (0 permisos en el Manifest).",
      "android.permission.READ_MEDIA_IMAGES."
    ],
    correctIndex: 2,
    rubricNote: "Exacto: Al utilizar el contrato nativo TakePicturePreview, la captura es delegada por un Intent a la aplicación de cámara del sistema, sin requerir permisos peligrosos.",
    fileRef: "ChecklistScreen.kt (Líneas 150-157)"
  },
  {
    id: "q-4",
    question: "¿Qué problema arquitectónico resolvió la creación de PlanFormState en el Sprint de Optimización?",
    options: [
      "Permitió que la aplicación compile en dispositivos con Android 4.4.",
      "Eliminó el antipatrón de Parameter Explosion, reduciendo la firma de NewPlanFormTab de 17 a 3 parámetros.",
      "Reemplazó a la base de datos Room por persistencia en memoria volátil.",
      "Evitó tener que registrar TypeConverters para los enums en Room."
    ],
    correctIndex: 1,
    rubricNote: "100% Rúbrica: Parameter Explosion acopla los componentes. PlanFormState encapsula el estado inmutable según UDF.",
    fileRef: "PlannerViewModel.kt (Líneas 316-342)"
  },
  {
    id: "q-5",
    question: "¿Por qué la función ImmersionLevel.displayName() se ubica en ImmersionPlan.kt y no dentro de PlannerScreen.kt?",
    options: [
      "Porque los Composables no pueden contener expresiones when.",
      "Porque es una función de dominio que describe la entidad y debe ser compartida sin acoplar pantallas entre sí.",
      "Porque Room requiere obligatoriamente que las extensiones estén en el mismo archivo de la entidad.",
      "Para que el compilador de Kotlin optimice los métodos como inline."
    ],
    correctIndex: 1,
    rubricNote: "Dominio Puro: Ubicar funciones de presentación del dominio en las entidades previene que HistoryScreen tenga que importar a PlannerScreen.",
    fileRef: "ImmersionPlan.kt (Líneas 79-85)"
  },
  {
    id: "q-6",
    question: "¿Qué efecto tiene SharingStarted.WhileSubscribed(5_000) en el StateFlow del Historial?",
    options: [
      "Cancela la corrutina después de exactamente 5 segundos de iniciada la app.",
      "Mantiene el flujo activo 5 segundos después de que la pantalla se oculte, evitando reinicios del cálculo ante rotaciones de pantalla.",
      "Limita el tiempo de respuesta de la base de datos a 5.000 milisegundos.",
      "Recarga automáticamente la lista desde SQLite cada 5 segundos."
    ],
    correctIndex: 1,
    rubricNote: "Patrón Oficial de Google: El buffer de 5.000 ms tolera cambios de configuración (rotación) sin reconstruir el upstream flow.",
    fileRef: "HistoryViewModel.kt (Línea 130)"
  },
  {
    id: "q-7",
    question: "¿Cómo evita AquaCheckDatabase que dos hilos creen instancias duplicadas de la base de datos?",
    options: [
      "Utilizando un bloque synchronized(this) y la anotación @Volatile en la variable INSTANCE (Singleton Thread-Safe).",
      "Creando una nueva conexión SQLite en cada consulta con Room.databaseBuilder.",
      "Delegando la conexión al Dispatcher Main de Kotlin Coroutines.",
      "Implementando un pool de conexiones con un semáforo de 5 hilos."
    ],
    correctIndex: 0,
    rubricNote: "Patrón Singleton Canónico: @Volatile asegura visibilidad entre hilos y synchronized(this) evita carreras de inicialización.",
    fileRef: "AquaCheckDatabase.kt (Líneas 90-114)"
  },
  {
    id: "q-8",
    question: "¿Qué mecanismo implementa AppNavigation.kt para impedir que un usuario con rol BUZO acceda al Planificador?",
    options: [
      "Oculta la opción en el BottomNav y además tiene una guardia con LaunchedEffect en la ruta para redirigir al Dashboard si se fuerza la URL.",
      "Deshabilita el botón de navegación mediante Modifier.clickable(enabled = false).",
      "Lanza una excepción SecurityException que reinicia la aplicación.",
      "Bloquea la pantalla con una alerta que no se puede cerrar."
    ],
    correctIndex: 0,
    rubricNote: "Seguridad en Dos Capas (RBAC): Filtrado de interfaz para el usuario normal + guardia activa en NavHost para evitar accesos indebidos.",
    fileRef: "AppNavigation.kt (Líneas 328-337)"
  },
  {
    id: "q-9",
    question: "¿Por qué en ChecklistViewModel se utilizó una función inline privada updateDraft()?",
    options: [
      "Para que el código se ejecute en un hilo secundario de Coroutines.",
      "Para eliminar más de 60 líneas de código repetido al mutar el Map inmutable de respuestas en borrador (Principio DRY).",
      "Porque Room exige que los métodos de borrador sean funciones inline.",
      "Para convertir el Map de respuestas en una lista de Room automáticamente."
    ],
    correctIndex: 1,
    rubricNote: "Punto 2 de Optimización: updateDraft deduplicó 4 métodos conmutadores a simples one-liners atómicos.",
    fileRef: "ChecklistViewModel.kt (Líneas 145-165)"
  },
  {
    id: "q-10",
    question: "En la entrega final de DIRECTEMAR, ¿cómo se valida que el Supervisor no firme sin haber verificado los ítems de seguridad?",
    options: [
      "El sistema no lo valida, confía en el supervisor.",
      "La función validateChecklist() exige que 100% de ítems estén evaluados, justificados si hay rechazo/foto, y que se marque la Declaración Jurada legal.",
      "Se requiere una firma física escaneada mediante OCR con Google ML Kit.",
      "Solo se requiere que el buzo haya colocado su huella dactilar biométrica."
    ],
    correctIndex: 1,
    rubricNote: "Cumplimiento D.S. N° 752: Las 4 reglas de validateChecklist() garantizan que ninguna faena sea autorizada con omisiones de seguridad.",
    fileRef: "ChecklistViewModel.kt (Líneas 237-290)"
  }
];

// ─── 4. CRONÓMETRO OFICIAL DE 15 MINUTOS SEGÚN PAUTA DSY1105 ───────────────────

window.OFFICIAL_TIMELINE_PHASES = [
  {
    phase: 1,
    title: "Ejecución, Contexto VcM y Flujo Principal",
    timeRange: "00:00 - 02:00 (2 min)",
    startSeconds: 0,
    endSeconds: 120,
    color: "#1E4685",
    actionEmulator: "Mostrar LoginScreen → Ingresar con 'Supervisor de Buceo' → Llegar al Dashboard.",
    fileToProject: "LoginScreen.kt / AquaCheckRepository.kt (insertMockUsers)",
    keyStatement: "“AquaCheck resuelve la falta de trazabilidad en centros de cultivo bajo normativa DIRECTEMAR digitalizando el pre y post chequeo.”"
  },
  {
    phase: 2,
    title: "Pantallas, Navegación RBAC, Formulario y Validaciones",
    timeRange: "02:00 - 05:00 (3 min)",
    startSeconds: 120,
    endSeconds: 300,
    color: "#0D5F8A",
    actionEmulator: "Navegar a Planificador → Intentar guardar vacío (mostrar errores rojos) → Llenar campos y agregar buzos con InputChip.",
    fileToProject: "PlannerViewModel.kt (validateForm) y PlannerComponents.kt",
    keyStatement: "“Implementamos UDF con PlanFormState inmutable. La vista jamás valida, solo refleja isError y supportingText reactivamente.”"
  },
  {
    phase: 3,
    title: "StateFlow, Listas Reactivas, Búsqueda y Filtros",
    timeRange: "05:00 - 07:00 (2 min)",
    startSeconds: 300,
    endSeconds: 420,
    color: "#1A6B3A",
    actionEmulator: "Ir a Historial → Teclear en buscador → Seleccionar FilterChip 'Finalizadas' → Abrir modal de detalle.",
    fileToProject: "HistoryViewModel.kt (bloque combine) y HistoryComponents.kt",
    keyStatement: "“El operador combine() fusiona 4 flujos en memoria a 60 FPS sin golpear el disco SQLite con nuevas consultas en cada tipeo.”"
  },
  {
    phase: 4,
    title: "Room SQLite, Arquitectura MVVM y Repositorio",
    timeRange: "07:00 - 10:00 (3 min)",
    startSeconds: 420,
    endSeconds: 600,
    color: "#7A1A1A",
    actionEmulator: "Abrir Checklist en ejecución → Mostrar ítems y firmas automáticas.",
    fileToProject: "AquaCheckDatabase.kt (Singleton @Volatile + TypeConverters) y AquaCheckRepository.kt",
    keyStatement: "“Garantizamos persistencia thread-safe con el patrón Singleton en Room. diverIds se serializa como CSV para evitar M:N pesadas.”"
  },
  {
    phase: 5,
    title: "Demostración de 2 Recursos Nativos del Dispositivo",
    timeRange: "10:00 - 12:00 (2 min)",
    startSeconds: 600,
    endSeconds: 720,
    color: "#5A3A7A",
    actionEmulator: "Tocar botón de cámara rápida (miniatura Bitmap) y botón de galería (Photo Picker seguro) en el ítem.",
    fileToProject: "ChecklistScreen.kt (TakePicturePreview y PickVisualMedia)",
    keyStatement: "“Usamos contratos nativos de AndroidX: 0 permisos en el Manifest, Privacy by Design y sin sobrecosto de CameraX.”"
  },
  {
    phase: 6,
    title: "Modificación de Código en Vivo Solicitada por el Docente",
    timeRange: "12:00 - 15:00 (3 min)",
    startSeconds: 720,
    endSeconds: 900,
    color: "#F5991D",
    actionEmulator: "Realizar el cambio pedido por el profesor en vivo en Android Studio, compilar y mostrar en el emulador.",
    fileToProject: "El archivo asignado en vivo (PlannerViewModel, ChecklistViewModel, etc.)",
    keyStatement: "“Modifico la regla en el ViewModel, compilo con Gradle y observamos cómo Compose actualiza la UI de inmediato.”"
  }
];
