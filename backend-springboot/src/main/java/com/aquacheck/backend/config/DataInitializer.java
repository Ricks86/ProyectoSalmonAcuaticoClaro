package com.aquacheck.backend.config;

import com.aquacheck.backend.model.ImmersionPlanEntity;
import com.aquacheck.backend.model.SafetyAlertEntity;
import com.aquacheck.backend.model.UserEntity;
import com.aquacheck.backend.repository.ImmersionPlanRepository;
import com.aquacheck.backend.repository.SafetyAlertRepository;
import com.aquacheck.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

/**
 * Inicializador de datos de prueba para AquaCheck Backend.
 *
 * Pre-carga los perfiles oficiales de AquaChile y un buzo mayor de 45 años sin test
 * de esfuerzo vigente para validar los bloqueos normativos de DIRECTEMAR en Swagger UI.
 */
@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner initDatabase(
            UserRepository userRepository,
            ImmersionPlanRepository planRepository,
            SafetyAlertRepository alertRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                log.info("Sembrando usuarios iniciales de AquaChile...");

                UserEntity supervisor = new UserEntity(
                        "Carlos Mendoza", "SUPERVISOR",
                        "carlos.mendoza@aquachile.cl", "admin123",
                        "12.345.678-9", 42, true, true,
                        "AVANZADO", 350, true
                );
                userRepository.save(supervisor);

                UserEntity buzoApto = new UserEntity(
                        "Pedro Pablo Gómez", "BUZO",
                        "pedro.gomez@aquachile.cl", "buzo123",
                        "17.892.341-2", 29, true, true,
                        "INTERMEDIO", 84, false
                );
                userRepository.save(buzoApto);

                // BUZO > 45 AÑOS SIN TEST DE ESFUERZO: Caso crítico de prueba docente
                UserEntity buzoCritico = new UserEntity(
                        "Juan Pérez Miranda", "BUZO",
                        "juan.perez@aquachile.cl", "buzo123",
                        "11.223.344-5", 48, false, true,
                        "AVANZADO", 520, false
                );
                userRepository.save(buzoCritico);

                UserEntity prevencionista = new UserEntity(
                        "Dr. Roberto Arismendi", "PREVENCIONISTA",
                        "roberto.arismendi@aquachile.cl", "prev123",
                        "14.556.778-9", 46, true, true,
                        "INSTRUCTOR", 400, true
                );
                userRepository.save(prevencionista);

                UserEntity jefeCentro = new UserEntity(
                        "Claudio Salgado", "JEFE_CENTRO",
                        "claudio.salgado@aquachile.cl", "jefe123",
                        "10.998.877-6", 52, true, true,
                        "AVANZADO", 600, true
                );
                userRepository.save(jefeCentro);

                UserEntity rrhh = new UserEntity(
                        "Mariana Soto", "RECURSOS_HUMANOS",
                        "mariana.soto@aquachile.cl", "rrhh123",
                        "16.443.221-8", 38, true, true,
                        "GESTION", 0, false
                );
                userRepository.save(rrhh);

                log.info("Usuarios creados exitosamente (incluyendo buzo crítico Juan Pérez de 48 años).");
            }

            if (planRepository.count() == 0) {
                log.info("Sembrando faenas iniciales...");

                ImmersionPlanEntity plan1 = new ImmersionPlanEntity();
                plan1.setDate("2026-11-17");
                plan1.setLocation("Jaula 104 - Seno Skyring");
                plan1.setAssignedEquipment("Maleta de buceo liviano + Compresor Bauer");
                plan1.setWorkType("Inspección de Mallas Peceras");
                plan1.setImmersionLevel("INTERMEDIO");
                plan1.setNavyApproved(true);
                plan1.setDurationMinutes(45);
                plan1.setTableRecommendations("Tablas DIRECTEMAR - Descompresión 12m");
                plan1.setTemplateId(1);
                plan1.setStatus("EN_CURSO");
                plan1.setSupervisorId(1L);
                plan1.setDiverIds("2");
                plan1.setStandbyDiverId(2L);
                plan1.setOperationUuid(UUID.randomUUID().toString());
                planRepository.save(plan1);

                ImmersionPlanEntity plan2 = new ImmersionPlanEntity();
                plan2.setDate("2026-11-17");
                plan2.setLocation("Jaula 201 - Seno de Reloncaví");
                plan2.setAssignedEquipment("Equipo liviano + Compresor");
                plan2.setWorkType("Limpieza de Loínas de Fondo");
                plan2.setImmersionLevel("BASICO");
                plan2.setNavyApproved(true);
                plan2.setDurationMinutes(35);
                plan2.setStatus("PLANIFICADA");
                plan2.setSupervisorId(1L);
                plan2.setDiverIds("3"); // Asignado a Juan Pérez (> 45 años) para probar bloqueo
                plan2.setOperationUuid(UUID.randomUUID().toString());
                planRepository.save(plan2);

                log.info("Planes de inmersión iniciales creados.");
            }

            if (alertRepository.count() == 0) {
                SafetyAlertEntity alert = new SafetyAlertEntity(
                        1L,
                        "ALERTA_PREVENTIVA",
                        "MODERADA",
                        "Condición de viento en superficie alcanzó 18 nudos durante el zarpe de la mañana.",
                        "Carlos Mendoza"
                );
                alertRepository.save(alert);
            }
        };
    }
}
