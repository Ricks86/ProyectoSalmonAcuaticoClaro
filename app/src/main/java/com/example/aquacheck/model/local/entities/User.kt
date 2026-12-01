package com.example.aquacheck.model.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla de usuarios del sistema AquaCheck.
 *
 * Representa a cada persona que opera o supervisa una faena de buceo en los centros de AquaChile.
 * El rol determina qué acciones puede ejecutar dentro de la app (ej: solo el Prevencionista
 * puede crear plantillas; solo el Supervisor puede cerrar un chequeo).
 *
 * El alta de usuarios es gestionada externamente por RRHH; no existe flujo de registro en la app.
 *
 * @property id Llave primaria autogenerada por Room.
 * @property name Nombre completo del trabajador tal como aparece en su credencial de empresa.
 * @property role Cargo operativo del usuario, que define sus permisos dentro de la app.
 */
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val role: UserRole,
    val rut: String = "",
    val email: String = "",
    val password: String = "Aqua2026!",
    val age: Int = 30,
    val bmi: Double = 23.5,
    val preOccupationalExamValid: Boolean = true,
    val calbucoSchoolScore: Int = 90,
    val preventiveSurveyPassed: Boolean = true,
    val effortTestValid: Boolean = true,
    val syncStatus: String = "SYNCED",
    val centersCsv: String = "Centro Melinka, Centro Huito",
    val isEnabled: Boolean = true,
    val lastDiveTimestamp: Long? = null,
    val diveSchoolGrade: String = "Buzo Comercial — Escuela Calbuco"
) : java.io.Serializable

/**
 * Documento simulado dentro de la carpeta documental del buzo (fichas AST y antecedentes médicos).
 * Solo contiene datos ficticios/simulados para fines académicos.
 */
data class SimulatedDiverDocument(
    val id: String,
    val title: String,
    val category: String, // "Ficha AST" o "Documento Médico Simulado"
    val issueDate: String,
    val status: String,
    val summary: String
)

/**
 * Genera la lista de centros asociados al buzo a partir de [User.centersCsv].
 */
fun User.assignedCenters(): List<String> =
    centersCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

/**
 * Genera la carpeta documental simulada (fichas AST y documentos médicos ficticios) del buzo.
 */
fun User.simulatedDocuments(): List<SimulatedDiverDocument> = listOf(
    SimulatedDiverDocument(
        id = "AST-${id}-01",
        title = "Ficha AST N° ${100 + id} — Análisis Seguro de Trabajo (Faena Submarina)",
        category = "Ficha AST",
        issueDate = "2026-11-28",
        status = if (preventiveSurveyPassed) "Vigente / Firmada" else "Pendiente de Revisión",
        summary = "Evaluación de riesgos en jaula, corrientes, rescate en superficie y chequeo umbilical (Simulado)."
    ),
    SimulatedDiverDocument(
        id = "MED-${id}-01",
        title = "Certificado Médico Hiperbárico y Preocupacional (Simulado)",
        category = "Documento Médico Simulado",
        issueDate = "2026-10-15",
        status = if (preOccupationalExamValid) "Apto para Inmersión" else "Vencido / No Apto",
        summary = "IMC: $bmi | Edad: $age años | Test de Esfuerzo: ${if (effortTestValid) "Vigente" else "Pendiente"} (Datos ficticios)."
    ),
    SimulatedDiverDocument(
        id = "ESC-${id}-01",
        title = "Acreditación Escuela de Buceo ($diveSchoolGrade)",
        category = "Certificación Académica",
        issueDate = "2025-08-20",
        status = if (calbucoSchoolScore >= 70) "Aprobado ($calbucoSchoolScore/100 pts)" else "Puntaje Insuficiente ($calbucoSchoolScore/100)",
        summary = "Registro simulado de grado y puntaje de escuela de buceo para habilitación en faenas."
    )
)

/**
 * Cargos operativos reconocidos en las faenas de buceo de AquaChile.
 *
 * - [BUZO]: Ejecuta la inmersión. Protagonista del checklist Pre/Post.
 * - [BUZO_DE_EMERGENCIA]: Buzo en standby en superficie, listo para asistir en caso de emergencia.
 * - [SUPERVISOR]: Responsable en superficie de validar el chequeo y autorizar el descenso.
 * - [JEFE_DE_CENTRO]: Administra el centro de engorde; puede revisar historial y planes.
 * - [PREVENCIONISTA]: Crea y gestiona las plantillas de seguridad que se asignan a cada plan.
 * - [RECURSOS_HUMANOS]: Administra parámetros de seguridad y fichas médicas/antecedentes de buzos.
 */
enum class UserRole {
    BUZO,
    BUZO_DE_EMERGENCIA,
    SUPERVISOR,
    JEFE_DE_CENTRO,
    PREVENCIONISTA,
    RECURSOS_HUMANOS
}

/**
 * Determina si el rol corresponde a personal operativo de inmersión (Buzo profesional o de emergencia).
 *
 * Bajo la arquitectura de Control de Acceso Basado en Roles (RBAC) de AquaCheck:
 * - Los buzos solo tienen acceso a Dashboard ("Mi Turno"), Historial personal y su Perfil.
 * - No tienen autorización para planificar faenas, ejecutar o firmar checklists de supervisión
 *   ni acceder a informes analíticos de rendimiento.
 */
fun UserRole.isDiver(): Boolean = this == UserRole.BUZO || this == UserRole.BUZO_DE_EMERGENCIA

/**
 * Determina si el rol cuenta con privilegios administrativos o de supervisión técnica en superficie
 * (Supervisor de buceo, Jefe de centro, Prevencionista de riesgos o Recursos Humanos).
 *
 * Tienen acceso al Planificador de faenas, ejecución y firma de Checklists
 * e Informes analíticos de rendimiento de seguridad.
 */
fun UserRole.isAdminOrSupervisor(): Boolean = !this.isDiver()

/**
 * Determina si el rol tiene privilegios para acceder al módulo de Recursos Humanos,
 * configuración de parámetros dinámicos de seguridad y edición de antecedentes médicos.
 */
fun UserRole.canManageHr(): Boolean =
    this == UserRole.RECURSOS_HUMANOS || this == UserRole.PREVENCIONISTA || this == UserRole.JEFE_DE_CENTRO

/**
 * Convierte el [UserRole] en una etiqueta legible en español para mostrar en la UI.
 * Centraliza la lógica de presentación del rol en toda la aplicación.
 */
fun UserRole.displayName(): String = when (this) {
    UserRole.BUZO               -> "Buzo Profesional"
    UserRole.BUZO_DE_EMERGENCIA -> "Buzo de Emergencia"
    UserRole.SUPERVISOR         -> "Supervisor de Buceo"
    UserRole.JEFE_DE_CENTRO     -> "Jefe de Centro"
    UserRole.PREVENCIONISTA     -> "Prevencionista de Riesgos"
    UserRole.RECURSOS_HUMANOS   -> "Recursos Humanos"
}

/**
 * Categorías de perfil para la presentación adaptativa de credenciales y datos.
 *
 * En la normativa marítima chilena (DIRECTEMAR / Armada de Chile), tanto los buzos
 * como los supervisores de buceo deben portar y acreditar matrícula marítima vigente,
 * examen médico hiperbárico y bitácora de inmersiones. Por lo tanto, se agrupan en
 * la categoría operativa [OPERATIVE].
 *
 * El Jefe de Centro, el Prevencionista de Riesgos y Recursos Humanos desempeñan roles de gestión institucional,
 * fiscalización y administración general, agrupándose en la categoría administrativa [ADMINISTRATIVE].
 */
enum class ProfileCategory {
    /** Buzo profesional, Buzo de emergencia y Supervisor de buceo. */
    OPERATIVE,
    /** Jefe de centro, Prevencionista de riesgo y Recursos Humanos. */
    ADMINISTRATIVE
}

/**
 * Resuelve la categoría de visualización de perfil según las exigencias del rol.
 */
fun UserRole.toProfileCategory(): ProfileCategory = when (this) {
    UserRole.BUZO,
    UserRole.BUZO_DE_EMERGENCIA,
    UserRole.SUPERVISOR -> ProfileCategory.OPERATIVE

    UserRole.JEFE_DE_CENTRO,
    UserRole.PREVENCIONISTA,
    UserRole.RECURSOS_HUMANOS -> ProfileCategory.ADMINISTRATIVE
}
