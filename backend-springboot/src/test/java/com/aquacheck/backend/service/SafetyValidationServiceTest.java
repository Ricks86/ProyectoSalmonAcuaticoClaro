package com.aquacheck.backend.service;

import com.aquacheck.backend.dto.ChecklistAnswerDto;
import com.aquacheck.backend.dto.ChecklistSyncRequest;
import com.aquacheck.backend.dto.ChecklistSyncResponse;
import com.aquacheck.backend.model.*;
import com.aquacheck.backend.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Suite de pruebas unitarias para el motor de reglas de seguridad en servidor [SafetyValidationService].
 */
@ExtendWith(MockitoExtension.class)
class SafetyValidationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ChecklistRecordRepository checklistRecordRepository;

    @Mock
    private ChecklistAnswerRepository checklistAnswerRepository;

    @Mock
    private PostDiveLogRepository postDiveLogRepository;

    @Mock
    private SafetyAlertRepository safetyAlertRepository;

    @Mock
    private ImmersionPlanRepository immersionPlanRepository;

    private SafetyValidationService service;

    @BeforeEach
    void setUp() {
        service = new SafetyValidationService(
                userRepository,
                checklistRecordRepository,
                checklistAnswerRepository,
                postDiveLogRepository,
                safetyAlertRepository,
                immersionPlanRepository
        );
    }

    @Test
    void cuandoBuzoEsMayorDe45SinTestDeEsfuerzo_debeLanzar422YCrearAlertaInborrable() {
        // Buzo de 48 años con effortTestValid = false
        UserEntity buzoMayor = new UserEntity(
                "Juan Pérez", "BUZO", "juan@aquachile.cl", "123",
                "11.223.344-5", 48, false, true, "AVANZADO", 500, false
        );
        buzoMayor.setId(3L);

        when(userRepository.findById(3L)).thenReturn(Optional.of(buzoMayor));
        when(checklistRecordRepository.findByOperationUuid(any())).thenReturn(Optional.empty());

        ChecklistSyncRequest request = new ChecklistSyncRequest();
        request.setDiverId(3L);
        request.setSupervisorId(1L);
        request.setImmersionPlanId(10L);
        request.setType("PRE");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> {
            service.validateAndSaveChecklist(request);
        });

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, ex.getStatusCode());
        assertTrue(ex.getReason().contains("BLOQUEO DIRECTEMAR EN SERVIDOR"));
        assertTrue(ex.getReason().contains("Test de Esfuerzo"));

        // Verificar que se guardó la alerta crítica
        verify(safetyAlertRepository, times(1)).save(any(SafetyAlertEntity.class));
    }

    @Test
    void cuandoEquipoCriticoEstaRechazado_debeLanzar422YCrearAlerta() {
        UserEntity buzoApto = new UserEntity(
                "Pedro Gómez", "BUZO", "pedro@aquachile.cl", "123",
                "17.892.341-2", 28, true, true, "INTERMEDIO", 50, false
        );
        buzoApto.setId(2L);

        when(userRepository.findById(2L)).thenReturn(Optional.of(buzoApto));
        when(checklistRecordRepository.findByOperationUuid(any())).thenReturn(Optional.empty());

        ChecklistAnswerDto answer = new ChecklistAnswerDto();
        answer.setTemplateItemId(1L);
        answer.setEquipmentType("MALETA_AIRE");
        answer.setStatus("RECHAZADO");
        answer.setMockImageUri("content://foto_maleta");

        ChecklistSyncRequest request = new ChecklistSyncRequest();
        request.setDiverId(2L);
        request.setSupervisorId(1L);
        request.setImmersionPlanId(10L);
        request.setType("PRE");
        request.setAnswers(Collections.singletonList(answer));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> {
            service.validateAndSaveChecklist(request);
        });

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, ex.getStatusCode());
        assertTrue(ex.getReason().contains("MALETA_AIRE"));
        verify(safetyAlertRepository, times(1)).save(any(SafetyAlertEntity.class));
    }

    @Test
    void cuandoEquipoCriticoNoTieneFoto_debeLanzar422() {
        UserEntity buzoApto = new UserEntity(
                "Pedro Gómez", "BUZO", "pedro@aquachile.cl", "123",
                "17.892.341-2", 28, true, true, "INTERMEDIO", 50, false
        );
        buzoApto.setId(2L);

        when(userRepository.findById(2L)).thenReturn(Optional.of(buzoApto));
        when(checklistRecordRepository.findByOperationUuid(any())).thenReturn(Optional.empty());

        ChecklistAnswerDto answer = new ChecklistAnswerDto();
        answer.setTemplateItemId(2L);
        answer.setEquipmentType("DISPOSITIVO_CENSUS");
        answer.setStatus("APROBADO");
        answer.setMockImageUri(null); // Sin fotografía

        ChecklistSyncRequest request = new ChecklistSyncRequest();
        request.setDiverId(2L);
        request.setSupervisorId(1L);
        request.setImmersionPlanId(10L);
        request.setType("PRE");
        request.setAnswers(Collections.singletonList(answer));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> {
            service.validateAndSaveChecklist(request);
        });

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, ex.getStatusCode());
        assertTrue(ex.getReason().contains("sin fotografía de línea base obligatoria"));
    }

    @Test
    void cuandoChecklistCumpleTodosLosRequisitos_debeAprobarConSemaforoVerde() {
        UserEntity buzoApto = new UserEntity(
                "Pedro Gómez", "BUZO", "pedro@aquachile.cl", "123",
                "17.892.341-2", 28, true, true, "INTERMEDIO", 50, false
        );
        buzoApto.setId(2L);

        when(userRepository.findById(2L)).thenReturn(Optional.of(buzoApto));
        when(checklistRecordRepository.findByOperationUuid(any())).thenReturn(Optional.empty());

        ChecklistRecordEntity savedRecord = new ChecklistRecordEntity();
        savedRecord.setId(100L);
        savedRecord.setTrafficLightStatus("VERDE");
        when(checklistRecordRepository.save(any())).thenReturn(savedRecord);

        ChecklistAnswerDto answer = new ChecklistAnswerDto();
        answer.setTemplateItemId(1L);
        answer.setEquipmentType("ALETAS");
        answer.setStatus("APROBADO");
        answer.setMockImageUri("content://foto_aletas");

        ChecklistSyncRequest request = new ChecklistSyncRequest();
        request.setDiverId(2L);
        request.setSupervisorId(1L);
        request.setImmersionPlanId(10L);
        request.setType("PRE");
        request.setAnswers(Collections.singletonList(answer));

        ChecklistSyncResponse response = service.validateAndSaveChecklist(request);

        assertTrue(response.isSuccess());
        assertEquals("VERDE", response.getTrafficLightStatus());
        verify(checklistAnswerRepository, times(1)).save(any());
    }

    @Test
    void cuandoVelocidadAscensoSupera9MMin_debeGenerarAlertaCriticaYMarcarViolacion() {
        PostDiveLogEntity log = new PostDiveLogEntity();
        log.setImmersionPlanId(10L);
        log.setDiverId(2L);
        log.setDiverName("Pedro Gómez");
        log.setRecordedBySupervisor("Carlos Mendoza");
        log.setMaxDepthMeters(25.0);
        log.setBottomTimeMinutes(40);
        log.setMaxDescentSpeedMMin(18.0);
        log.setMaxAscentSpeedMMin(12.5); // Infracción (> 9.0)

        when(postDiveLogRepository.findByOperationUuid(any())).thenReturn(Optional.empty());
        when(postDiveLogRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PostDiveLogEntity result = service.validateAndSavePostDiveLog(log);

        assertTrue(result.getHasSpeedViolation());

        ArgumentCaptor<SafetyAlertEntity> alertCaptor = ArgumentCaptor.forClass(SafetyAlertEntity.class);
        verify(safetyAlertRepository, times(1)).save(alertCaptor.capture());

        SafetyAlertEntity savedAlert = alertCaptor.getValue();
        assertEquals("EXCESO_VELOCIDAD_ASCENSO", savedAlert.getAlertType());
        assertEquals("CRITICA", savedAlert.getSeverity());
    }
}
