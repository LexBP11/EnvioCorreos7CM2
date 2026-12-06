package com.ipn.mx.controller;

import com.ipn.mx.dto.RespuestaEmail;
import com.ipn.mx.dto.RespuestaError;
import com.ipn.mx.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/email")
@Tag(name = "Correo electronico", description = "Envio de correos con archivo adjunto mediante Gmail (SMTP)")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @Operation(
            summary = "Enviar un correo con archivo adjunto",
            description = "Recibe los datos como multipart/form-data: destinatario, asunto, cuerpo y un archivo "
                    + "adjunto obligatorio (PDF, imagen, etc., maximo 10 MB). El correo se envia desde la cuenta "
                    + "de Gmail configurada en el servidor."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Correo enviado correctamente",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = RespuestaEmail.class))),
            @ApiResponse(responseCode = "400", description = "Faltan datos, el correo no es valido o el archivo esta vacio",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = RespuestaError.class))),
            @ApiResponse(responseCode = "413", description = "El archivo adjunto supera el tamano maximo (10 MB)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = RespuestaError.class))),
            @ApiResponse(responseCode = "500", description = "Gmail rechazo las credenciales o no se pudo enviar el correo",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = RespuestaError.class)))
    })
    @PostMapping(value = "/send",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RespuestaEmail> enviarCorreo(
            @Parameter(description = "Correo electronico del destinatario", example = "destinatario@gmail.com")
            @RequestParam("destinatario")
            @NotBlank(message = "El destinatario es obligatorio")
            @Email(message = "El destinatario debe ser un correo valido")
            String destinatario,

            @Parameter(description = "Asunto del correo", example = "Reporte de la practica")
            @RequestParam("asunto")
            @NotBlank(message = "El asunto es obligatorio")
            @Size(max = 200, message = "El asunto no debe superar 200 caracteres")
            String asunto,

            @Parameter(description = "Texto del mensaje", example = "Hola, te envio el reporte adjunto.")
            @RequestParam("cuerpo")
            @NotBlank(message = "El cuerpo del mensaje es obligatorio")
            String cuerpo,

            @Parameter(description = "Archivo adjunto obligatorio (PDF, imagen, etc.)")
            @RequestParam("archivo")
            MultipartFile archivo
    ) {
        emailService.enviarCorreoConAdjunto(destinatario, asunto, cuerpo, archivo);

        RespuestaEmail respuesta = new RespuestaEmail(
                "Correo enviado correctamente",
                destinatario,
                asunto,
                archivo.getOriginalFilename(),
                archivo.getSize(),
                LocalDateTime.now()
        );
        return ResponseEntity.ok(respuesta);
    }
}
