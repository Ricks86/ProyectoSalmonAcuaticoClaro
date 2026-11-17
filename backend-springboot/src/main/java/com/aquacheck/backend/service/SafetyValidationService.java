package com.aquacheck.backend.service;

import com.aquacheck.backend.dto.ChecklistAnswerDto;
import com.aquacheck.backend.dto.ChecklistSyncRequest;
import com.aquacheck.backend.dto.ChecklistSyncResponse;
import com.aquacheck.backend.model.*;
import com.aquacheck.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

/**
 * Motor Central de Reglas de Seguridad y Validación Normativa DIRECTEMAR en Servidor.
 *
 * Garantiza que ninguna faena acuícola sea autorizada si incumple parámetros fisiológicos
 * críticos o requisitos de equipamiento, independientemente de lo que envíe el cliente móvil.
 */
@Service
public class SafetyValidationService {

    private static final List<String> CRITICAL_EQUIPMENTS = Arrays.asList(
            "MALETA_AIRE",
            "FILTROS_COMPRESOR",
            "ALETAS",
            "DISPOSITIVO_CENSUS",
            "COMPRESOR",
            "BUZO_EMERGENCIA"
    );

    private final UserRepository userRepository;
    private final ChecklistRecordRepository checklistRecordRepository;
    private final ChecklistAnswerRepository checklistAnswerRepository;
    private final PostDiveLogRepository postDiveLogRepository;
    private final SafetyAlertRepository safetyAlertRepository;
    private final ImmersionPlanRepository immersionPlanRepository;

    public SafetyValidationService(
            UserRepository userRepository,
            ChecklistRecordRepository checklistRecordRepository,
            ChecklistAnswerRepository checklistAnswerRepository,
            PostDiveLogRepository postDiveLogRepository,
            SafetyAlertRepository safetyAlertRepository,
            ImmersionPlanRepository immersionPlanRepository) {
        this.userRepository = userRepository;
        this.checklistRecordRepository = checklistRecordRepository;
        this.checklistAnswerRepository = checklistAnswerRepository;
        this.postDiveLogRepository = postDiveLogRepository;
        this.safetyAlertRepository = safetyAlertRepository;
        this.immersionPlanRepository = immersionPlanRepository;
    }

    /**
     * Valida y procesa un checklist pre o post inmersión aplicando las reglas obligatorias de DIRECTEMAR.
     *
     * @param request Datos del checklist y respuestas transmitidas.
     * @return Respuesta de confirmación con estado del semáforo.
     */
    @Transactional
    public ChecklistSyncResponse validateAndSaveChecklist(ChecklistSyncRequest request) {
        // Verificar idempotencia mediante operationUuid
        var existingRecord = checklistRecordRepository.findByOperationUuid(request.getOperationUuid());
        if (existingRecord.isPresent()) {
            return new ChecklistSyncResponse(
                    true,
                    existingRecord.get().getTrafficLightStatus(),
                    "Checklist ya sincronizado previamente (Idempotencia garantizada)",
                    existingRecord.get().getId(),
                    request.getOperationUuid()
            );
        }

        // Obtener usuarios involucrados
        UserEntity diver = userRepository.findById(request.getDiverId())
                .orElse(null);
        UserEntity supervisor = userRepository.findById(request.getSupervisorId())
                .orElse(null);

        String supervisorName = supervisor != null ? supervisor.getName() : "Supervisor ID " + request.getSupervisorId();

        // ─── REGLA CRÍTICA 1: Buzo > 45 años sin Test de Esfuerzo Hiperbárico ────
        if (diver != null && diver.getAge() > 45 && !diver.isEffortTestValid()) {
            String alertMsg = String.format(
                    "BLOQUEO DIRECTEMAR EN SERVIDOR: El buzo asignado %s (RUT: %s, Edad: %d años) " +
                    "NO cuenta con Test de Esfuerzo Hiperbárico vigente (Exigencia Anexo Técnico A). " +
                    "Se bloquea el zarpe de la faena.",
                    diver.getName(), diver.getRut(), diver.getAge()
            );

            // Registro inborrable de auditoría
            SafetyAlertEntity alert = new SafetyAlertEntity(
                    request.getImmersionPlanId(),
                    "BLOQUEO_SEMAFORO_ROJO",
                    "CRITICA",
                    alertMsg,
                    supervisorName
            );
            safetyAlertRepository.save(alert);

            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, alertMsg);
        }

        // ─── REGLA CRÍTICA 2: Equipos Críticos Rechazados o Sin Fotografía Forense ──
        if (request.getAnswers() != null) {
            for (ChecklistAnswerDto answer : request.getAnswers()) {
                if (answer.getEquipmentType() != null && CRITICAL_EQUIPMENTS.contains(answer.getEquipmentType())) {
                    boolean isRejected = "RECHAZADO".equalsIgnoreCase(answer.getStatus());
                    boolean missingPhoto = answer.getMockImageUri() == null || answer.getMockImageUri().trim().isEmpty();

                    if (isRejected || missingPhoto) {
                        String detail = isRejected ? "evaluado como NO CUMPLE (RECHAZADO)" : "sin fotografía de línea base obligatoria";
                        String alertMsg = String.format(
                                "BLOQUEO DIRECTEMAR EN SERVIDOR: Equipo crítico %s %s. " +
                                "Faena detenida por protocolo Cero Omisiones.",
                                answer.getEquipmentType(), detail
                        );

                        SafetyAlertEntity alert = new SafetyAlertEntity(
                                request.getImmersionPlanId(),
                                "BLOQUEO_SEMAFORO_ROJO",
                                "CRITICA",
                                alertMsg,
                                supervisorName
                        );
                        safetyAlertRepository.save(alert);

                        throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, alertMsg);
                    }
                }
            }
        }

        // Guardar Checklist Record
        ChecklistRecordEntity record = new ChecklistRecordEntity();
        record.setImmersionPlanId(request.getImmersionPlanId());
        record.setDiverId(request.getDiverId());
        record.setSupervisorId(request.getSupervisorId());
        record.setType(request.getType());
        record.setTimestamp(request.getTimestamp() != null ? request.getTimestamp() : System.currentTimeMillis());
        record.setTrafficLightStatus("VERDE");
        record.setSyncStatus("SYNCED");
        record.setOperationUuid(request.getOperationUuid());

        ChecklistRecordEntity savedRecord = checklistRecordRepository.save(record);

        // Guardar Respuestas individuales
        if (request.getAnswers() != null) {
            for (ChecklistAnswerDto aDto : request.getAnswers()) {
                ChecklistAnswerEntity aEntity = new ChecklistAnswerEntity();
                aEntity.setRecordId(savedRecord.getId());
                aEntity.setTemplateItemId(aDto.getTemplateItemId());
                aEntity.setStatus(aDto.getStatus());
                aEntity.setEquipmentType(aDto.getEquipmentType());
                aEntity.setCapturedAtTimestamp(aDto.getCapturedAtTimestamp());
                aEntity.setResponsibleUserName(aDto.getResponsibleUserName());
                aEntity.setMockImageUri(aDto.getMockImageUri());
                aEntity.setSyncStatus("SYNCED");
                aEntity.setOperationUuid(aDto.getOperationUuid());
                checklistAnswerRepository.save(aEntity);
            }
        }

        // Actualizar estado del plan si corresponde
        immersionPlanRepository.findById(request.getImmersionPlanId()).ifPresent(plan -> {
            if ("PRE".equalsIgnoreCase(request.getType())) {
                plan.setStatus("EN_CURSO");
            } else if ("POST".equalsIgnoreCase(request.getType())) {
                plan.setStatus("FINALIZADA");
            }
            immersionPlanRepository.save(plan);
        });

        return new ChecklistSyncResponse(
                true,
                "VERDE",
                "Checklist validado y certificado exitosamente por el servidor.",
                savedRecord.getId(),
                request.getOperationUuid()
        );
    }

    /**
     * Valida y procesa la bitácora telemétrica post-inmersión, aplicando los límites de descompresión 24/9 m/min.
     *
     * @param log Registro telemétrico recibido desde el computador Census o cliente.
     * @return Entidad persistida con banderas de infracción actualizadas.
     */
    @Transactional
    public PostDiveLogEntity validateAndSavePostDiveLog(PostDiveLogEntity log) {
        var existingLog = postDiveLogRepository.findByOperationUuid(log.getOperationUuid());
        if (existingLog.isPresent()) {
            return existingLog.get();
        }

        boolean hasDescentViolation = log.getMaxDescentSpeedMMin() != null && log.getMaxDescentSpeedMMin() > 24.0;
        boolean hasAscentViolation = log.getMaxAscentSpeedMMin() != null && log.getMaxAscentSpeedMMin() > 9.0;

        log.setHasSpeedViolation(hasDescentViolation || hasAscentViolation);
        log.setSyncStatus("SYNCED");

        PostDiveLogEntity saved = postDiveLogRepository.save(log);

        // Generar Alertas Inborrables automáticas ante excesos de velocidad
        if (hasAscentViolation) {
            String msg = String.format(
                    "ALERTA HIPERBÁRICA CRÍTICA: Ascenso veloz a %.1f m/min (Límite normativo: 9.0 m/min). " +
                    "Buzo: %s. Riesgo inminente de Enfermedad por Descompresión (EDC). Notificado a Jefatura de Centro.",
                    log.getMaxAscentSpeedMMin(), log.getDiverName()
            );
            SafetyAlertEntity alert = new SafetyAlertEntity(
                    log.getImmersionPlanId(),
                    "EXCESO_VELOCIDAD_ASCENSO",
                    "CRITICA",
                    msg,
                    log.getRecordedBySupervisor()
            );
            safetyAlertRepository.save(alert);
        }

        if (hasDescentViolation) {
            String msg = String.format(
                    "ALERTA DE SEGURIDAD: Descenso a %.1f m/min superó el umbral seguro de 24.0 m/min. Buzo: %s.",
                    log.getMaxDescentSpeedMMin(), log.getDiverName()
            );
            SafetyAlertEntity alert = new SafetyAlertEntity(
                    log.getImmersionPlanId(),
                    "EXCESO_VELOCIDAD_DESCENSO",
                    "ALTA",
                    msg,
                    log.getRecordedBySupervisor()
            );
            safetyAlertRepository.save(alert);
        }

        return saved;
    }
}
