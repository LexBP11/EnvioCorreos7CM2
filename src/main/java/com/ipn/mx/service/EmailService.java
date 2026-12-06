package com.ipn.mx.service;

import org.springframework.web.multipart.MultipartFile;

public interface EmailService {

    /**
     * Envia un correo de texto con un archivo adjunto.
     *
     * @param destinatario correo de quien recibe
     * @param asunto       asunto del correo
     * @param cuerpo       texto del mensaje
     * @param archivo      archivo adjunto (obligatorio)
     */
    void enviarCorreoConAdjunto(String destinatario, String asunto, String cuerpo, MultipartFile archivo);
}
