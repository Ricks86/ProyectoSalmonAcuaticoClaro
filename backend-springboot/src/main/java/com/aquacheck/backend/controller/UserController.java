package com.aquacheck.backend.controller;

import com.aquacheck.backend.model.UserEntity;
import com.aquacheck.backend.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "2. Gestión de Personal (RRHH y Prevención)", description = "Administración de fichas médicas hiperbáricas, certificaciones y credenciales del personal de buceo.")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    @Operation(summary = "Listar personal", description = "Retorna el listado completo de buzos, supervisores y jefaturas de AquaChile.")
    public ResponseEntity<List<UserEntity>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener ficha de usuario por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<UserEntity> getUserById(@PathVariable Long id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar ficha médica/laboral", description = "Permite a RRHH o Prevención actualizar vigencia del examen médico o test de esfuerzo.")
    public ResponseEntity<UserEntity> updateUser(@PathVariable Long id, @RequestBody UserEntity updated) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        user.setName(updated.getName());
        user.setRole(updated.getRole());
        user.setAge(updated.getAge());
        user.setEffortTestValid(updated.isEffortTestValid());
        user.setMedicalExamValid(updated.isMedicalExamValid());
        user.setDiverLevel(updated.getDiverLevel());
        user.setTotalDives(updated.getTotalDives());
        user.setSupervisorLicenseValid(updated.isSupervisorLicenseValid());

        return ResponseEntity.ok(userRepository.save(user));
    }
}
