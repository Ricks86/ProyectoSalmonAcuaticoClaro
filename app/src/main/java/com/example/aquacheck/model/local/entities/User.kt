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
    val role: UserRole
) : java.io.Serializable

/**
 * Cargos operativos reconocidos en las faenas de buceo de AquaChile.
 *
 * - [BUZO]: Ejecuta la inmersión. Protagonista del checklist Pre/Post.
 * - [BUZO_DE_EMERGENCIA]: Buzo en standby en superficie, listo para asistir en caso de emergencia.
 * - [SUPERVISOR]: Responsable en superficie de validar el chequeo y autorizar el descenso.
 * - [JEFE_DE_CENTRO]: Administra el centro de engorde; puede revisar historial y planes.
 * - [PREVENCIONISTA]: Crea y gestiona las plantillas de seguridad que se asignan a cada plan.
 */
enum class UserRole {
    BUZO,
    BUZO_DE_EMERGENCIA,
    SUPERVISOR,
    JEFE_DE_CENTRO,
    PREVENCIONISTA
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
 * (Supervisor de buceo, Jefe de centro o Prevencionista de riesgos).
 *
 * Tienen acceso irrestricto al Planificador de faenas, ejecución y firma de Checklists
 * e Informes analíticos de rendimiento de seguridad.
 */
fun UserRole.isAdminOrSupervisor(): Boolean = !this.isDiver()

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
}

/**
 * Categorías de perfil para la presentación adaptativa de credenciales y datos.
 *
 * En la normativa marítima chilena (DIRECTEMAR / Armada de Chile), tanto los buzos
 * como los supervisores de buceo deben portar y acreditar matrícula marítima vigente,
 * examen médico hiperbárico y bitácora de inmersiones. Por lo tanto, se agrupan en
 * la categoría operativa [OPERATIVE].
 *
 * El Jefe de Centro y el Prevencionista de Riesgos desempeñan roles de gestión institucional,
 * fiscalización y administración general, agrupándose en la categoría administrativa [ADMINISTRATIVE].
 */
enum class ProfileCategory {
    /** Buzo profesional, Buzo de emergencia y Supervisor de buceo. */
    OPERATIVE,
    /** Jefe de centro y Prevencionista de riesgo. */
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
    UserRole.PREVENCIONISTA -> ProfileCategory.ADMINISTRATIVE
}
