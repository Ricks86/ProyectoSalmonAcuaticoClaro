package com.aquacheck.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de la especificación OpenAPI 3.0 para la documentación interactiva Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI aquaCheckOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AquaCheck API - Trazabilidad y Seguridad de Buceo Acuícola")
                        .description("Microservicio REST corporativo para faenas de buceo de AquaChile. "
                                + "Gestiona autenticación, planes de inmersión, bitácora telemétrica 24/9 m/min, "
                                + "alertas hiperbáricas inborrables y motor de validación en servidor conforme a normativa DIRECTEMAR.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipo de Ingeniería AquaCheck")
                                .email("soporte.tecnico@aquachile.cl")
                                .url("https://www.aquachile.com"))
                        .license(new License()
                                .name("Propiedad Corporativa AquaChile")
                                .url("https://www.aquachile.com")));
    }
}
