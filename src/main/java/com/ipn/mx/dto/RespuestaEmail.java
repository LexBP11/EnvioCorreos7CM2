package com.ipn.mx.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Respuesta que devuelve la API cuando el correo se envio correctamente.
 */
@Schema(description = "Respuesta de un envio exitoso")
public record RespuestaEmail(
        @Schema(description = "Mensaje de confirmacion", example = "Correo enviado correctamente")
        String mensaje,

        @Schema(description = "Correo del destinatario", example = "destinatario@gmail.com")
        String destinatario,

        @Schema(description = "Asunto del correo", example = "Reporte de la practica")
        String asunto,

        @Schema(description = "Nombre del archivo adjunto", example = "reporte.pdf")
        String archivoAdjunto,

        @Schema(description = "Tamano del archivo adjunto en bytes", example = "245760")
        long tamanoBytes,

        @Schema(description = "Fecha y hora del envio")
        LocalDateTime fechaEnvio
) {
}
