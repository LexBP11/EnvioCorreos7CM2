package com.ipn.mx.controller;

import com.ipn.mx.service.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba el controlador sin enviar correos reales: el servicio se sustituye por un mock.
 */
@WebMvcTest(EmailController.class)
class EmailControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmailService emailService;

    private final MockMultipartFile pdf = new MockMultipartFile(
            "archivo", "reporte.pdf", "application/pdf", "contenido de prueba".getBytes());

    @Test
    void enviaCorreoConAdjunto() throws Exception {
        mockMvc.perform(multipart("/api/email/send")
                        .file(pdf)
                        .param("destinatario", "destinatario@gmail.com")
                        .param("asunto", "Prueba")
                        .param("cuerpo", "Hola"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Correo enviado correctamente"))
                .andExpect(jsonPath("$.archivoAdjunto").value("reporte.pdf"));

        verify(emailService).enviarCorreoConAdjunto(
                eq("destinatario@gmail.com"), eq("Prueba"), eq("Hola"), any());
    }

    @Test
    void rechazaPeticionSinArchivo() throws Exception {
        mockMvc.perform(multipart("/api/email/send")
                        .param("destinatario", "destinatario@gmail.com")
                        .param("asunto", "Prueba")
                        .param("cuerpo", "Hola"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        verify(emailService, never()).enviarCorreoConAdjunto(any(), any(), any(), any());
    }

    @Test
    void rechazaCorreoInvalido() throws Exception {
        mockMvc.perform(multipart("/api/email/send")
                        .file(pdf)
                        .param("destinatario", "esto-no-es-un-correo")
                        .param("asunto", "Prueba")
                        .param("cuerpo", "Hola"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Datos invalidos"));

        verify(emailService, never()).enviarCorreoConAdjunto(any(), any(), any(), any());
    }
}
