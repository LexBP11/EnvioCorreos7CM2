package com.ipn.mx.exception;

import com.ipn.mx.dto.RespuestaError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.util.List;

/**
 * Convierte las excepciones en respuestas JSON con el codigo HTTP adecuado.
 */
@RestControllerAdvice
public class ManejadorErrores {

    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);

    // 400: no paso alguna validacion (@Email, @NotBlank, @Size)
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<RespuestaError> validacion(HandlerMethodValidationException ex) {
        List<String> detalles = ex.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .toList();
        return ResponseEntity.badRequest()
                .body(RespuestaError.de(400, "Datos invalidos", detalles));
    }

    // 400: falta un campo de texto (destinatario, asunto o cuerpo)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<RespuestaError> parametroFaltante(MissingServletRequestParameterException ex) {
        return ResponseEntity.badRequest()
                .body(RespuestaError.de(400, "Falta un dato obligatorio",
                        List.of("Falta el parametro '" + ex.getParameterName() + "'")));
    }

    // 400: no se envio el archivo adjunto
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<RespuestaError> archivoFaltante(MissingServletRequestPartException ex) {
        return ResponseEntity.badRequest()
                .body(RespuestaError.de(400, "Falta el archivo adjunto",
                        List.of("El parametro '" + ex.getRequestPartName() + "' es obligatorio")));
    }

    // 400: archivo vacio u otro dato incorrecto detectado en el servicio
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<RespuestaError> argumentoInvalido(IllegalArgumentException ex) {
        return ResponseEntity.badRequest()
                .body(RespuestaError.de(400, "Datos invalidos", List.of(ex.getMessage())));
    }

    // 413: el archivo pesa mas de lo permitido en application.properties
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<RespuestaError> archivoMuyGrande(MaxUploadSizeExceededException ex) {
        return ResponseEntity.status(413)
                .body(RespuestaError.de(413, "Archivo demasiado grande",
                        List.of("El archivo adjunto no debe superar 10 MB")));
    }

    // 500: Gmail rechazo el usuario o la contrasena de aplicacion
    @ExceptionHandler(MailAuthenticationException.class)
    public ResponseEntity<RespuestaError> credencialesInvalidas(MailAuthenticationException ex) {
        log.error("Gmail rechazo las credenciales", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(RespuestaError.de(500, "Error de autenticacion con Gmail",
                        List.of("Revisa MAIL_USERNAME y la contrasena de aplicacion en MAIL_PASSWORD")));
    }

    // 500: cualquier otro error al preparar o enviar el correo
    @ExceptionHandler(MailException.class)
    public ResponseEntity<RespuestaError> errorDeCorreo(MailException ex) {
        log.error("No se pudo enviar el correo", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(RespuestaError.de(500, "No se pudo enviar el correo", List.of(ex.getMessage())));
    }
}
