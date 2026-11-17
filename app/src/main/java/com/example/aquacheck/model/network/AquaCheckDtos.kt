package com.example.aquacheck.model.network

import com.google.gson.annotations.SerializedName

/**
 * Petición de autenticación de usuario.
 */
data class LoginRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

/**
 * Representación de usuario transferida por la API REST.
 */
data class UserDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String,
    @SerializedName("role") val role: String,
    @SerializedName("email") val email: String,
    @SerializedName("rut") val rut: String = "",
    @SerializedName("age") val age: Int = 30,
    @SerializedName("effortTestValid") val effortTestValid: Boolean = true,
    @SerializedName("medicalExamValid") val medicalExamValid: Boolean = true,
    @SerializedName("diverLevel") val diverLevel: String = "INTERMEDIO",
    @SerializedName("totalDives") val totalDives: Int = 0,
    @SerializedName("supervisorLicenseValid") val supervisorLicenseValid: Boolean = true,
    @SerializedName("syncStatus") val syncStatus: String = "SYNCED",
    @SerializedName("operationUuid") val operationUuid: String = ""
)

/**
 * DTO para la sincronización de planes de inmersión.
 */
data class ImmersionPlanDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("date") val date: String,
    @SerializedName("location") val location: String,
    @SerializedName("assignedEquipment") val assignedEquipment: String,
    @SerializedName("workType") val workType: String,
    @SerializedName("immersionLevel") val immersionLevel: String,
    @SerializedName("navyApproved") val navyApproved: Boolean,
    @SerializedName("durationMinutes") val durationMinutes: Int,
    @SerializedName("tableRecommendations") val tableRecommendations: String,
    @SerializedName("templateId") val templateId: Int?,
    @SerializedName("status") val status: String,
    @SerializedName("supervisorId") val supervisorId: Int?,
    @SerializedName("diverIds") val diverIds: String = "",
    @SerializedName("standbyDiverId") val standbyDiverId: Int? = null,
    @SerializedName("syncStatus") val syncStatus: String = "SYNCED",
    @SerializedName("operationUuid") val operationUuid: String = ""
)

/**
 * DTO de respuesta y evaluación individual de ítem de checklist.
 */
data class ChecklistAnswerDto(
    @SerializedName("templateItemId") val templateItemId: Int,
    @SerializedName("status") val status: String,
    @SerializedName("equipmentType") val equipmentType: String = "NONE",
    @SerializedName("capturedAtTimestamp") val capturedAtTimestamp: Long = 0L,
    @SerializedName("responsibleUserName") val responsibleUserName: String = "",
    @SerializedName("mockImageUri") val mockImageUri: String? = null,
    @SerializedName("operationUuid") val operationUuid: String = ""
)

/**
 * DTO para la transmisión atómica de un registro de checklist junto a sus respuestas.
 */
data class ChecklistSyncRequestDto(
    @SerializedName("recordId") val recordId: Int,
    @SerializedName("immersionPlanId") val immersionPlanId: Int,
    @SerializedName("diverId") val diverId: Int,
    @SerializedName("supervisorId") val supervisorId: Int,
    @SerializedName("type") val type: String,
    @SerializedName("timestamp") val timestamp: Long,
    @SerializedName("answers") val answers: List<ChecklistAnswerDto>,
    @SerializedName("operationUuid") val operationUuid: String = ""
)

/**
 * Respuesta del servidor tras procesar y validar un checklist de seguridad.
 */
data class ChecklistSyncResponseDto(
    @SerializedName("success") val success: Boolean,
    @SerializedName("trafficLightStatus") val trafficLightStatus: String,
    @SerializedName("message") val message: String,
    @SerializedName("recordId") val recordId: Int,
    @SerializedName("operationUuid") val operationUuid: String
)

/**
 * DTO para la bitácora telemétrica post-inmersión.
 */
data class PostDiveLogDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("immersionPlanId") val immersionPlanId: Int,
    @SerializedName("diverId") val diverId: Int,
    @SerializedName("diverName") val diverName: String,
    @SerializedName("recordedBySupervisor") val recordedBySupervisor: String,
    @SerializedName("timestamp") val timestamp: Long,
    @SerializedName("maxDepthMeters") val maxDepthMeters: Double,
    @SerializedName("bottomTimeMinutes") val bottomTimeMinutes: Int,
    @SerializedName("maxDescentSpeedMMin") val maxDescentSpeedMMin: Double,
    @SerializedName("maxAscentSpeedMMin") val maxAscentSpeedMMin: Double,
    @SerializedName("dataSource") val dataSource: String = "DISPOSITIVO_CENSUS",
    @SerializedName("observations") val observations: String = "",
    @SerializedName("hasSpeedViolation") val hasSpeedViolation: Boolean = false,
    @SerializedName("syncStatus") val syncStatus: String = "SYNCED",
    @SerializedName("operationUuid") val operationUuid: String = ""
)

/**
 * DTO para alertas de seguridad hiperbárica inborrables.
 */
data class SafetyAlertDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("immersionPlanId") val immersionPlanId: Int,
    @SerializedName("alertType") val alertType: String,
    @SerializedName("severity") val severity: String = "CRITICA",
    @SerializedName("message") val message: String,
    @SerializedName("createdAtTimestamp") val createdAtTimestamp: Long,
    @SerializedName("responsibleUser") val responsibleUser: String,
    @SerializedName("reviewStatus") val reviewStatus: String = "PENDIENTE_REVISION",
    @SerializedName("reviewedBy") val reviewedBy: String? = null,
    @SerializedName("reviewedAtTimestamp") val reviewedAtTimestamp: Long? = null,
    @SerializedName("syncStatus") val syncStatus: String = "SYNCED",
    @SerializedName("operationUuid") val operationUuid: String = ""
)

/**
 * DTO para que el Jefe de Centro revise y audite una alerta hiperbárica.
 */
data class ReviewAlertDto(
    @SerializedName("reviewedBy") val reviewedBy: String,
    @SerializedName("reviewStatus") val reviewStatus: String = "REVISADA_POR_JEFE_CENTRO"
)
