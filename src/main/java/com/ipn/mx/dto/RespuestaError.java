package com.ipn.mx.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Respuesta que devuelve la API cuando algo sale mal.
 */
@Schema(description = "Respuesta de error")
public record RespuestaError(
        @Schema(description = "Codigo HTTP", example = "400")
        int estado,

        @Schema(description = "Descripcion corta del error", example = "Datos invalidos")
        String error,

        @Schema(description = "Detalles del error", example = "[\"El destinatario debe ser un correo valido\"]")
        List<String> detalles,

        @Schema(description = "Fecha y hora del error")
        LocalDateTime fecha
) {
    public static RespuestaError de(int estado, String error, List<String> detalles) {
        return new RespuestaError(estado, error, detalles, LocalDateTime.now());
    }
}
