package com.ipn.mx.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Datos generales que muestra Swagger UI en la parte superior de la pagina.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiCorreos() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de envio de correos electronicos")
                        .version("1.0.0")
                        .description("API REST construida con Spring Boot 4 que envia correos "
                                + "electronicos con un archivo adjunto a traves del servidor SMTP de Gmail. "
                                + "Usa JavaMailSender y MimeMessageHelper."));
    }
}
