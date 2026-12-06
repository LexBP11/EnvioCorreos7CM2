package com.ipn.mx.service.impl;

import com.ipn.mx.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final String remitente;

    public EmailServiceImpl(JavaMailSender mailSender,
                            @Value("${spring.mail.username}") String remitente) {
        this.mailSender = mailSender;
        this.remitente = remitente;
    }

    @Override
    public void enviarCorreoConAdjunto(String destinatario, String asunto, String cuerpo, MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("El archivo adjunto es obligatorio y no puede estar vacio");
        }

        try {
            // 1. Se crea un mensaje MIME vacio (MIME permite texto + archivos en un mismo correo)
            MimeMessage mensaje = mailSender.createMimeMessage();

            // 2. MimeMessageHelper facilita llenarlo. "true" = multipart, necesario para adjuntar archivos
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, StandardCharsets.UTF_8.name());
            helper.setFrom(remitente);
            helper.setTo(destinatario);
            helper.setSubject(asunto);
            helper.setText(cuerpo, false); // false = texto plano, true = HTML

            // 3. Se adjunta el archivo recibido con su nombre y tipo originales
            String nombreArchivo = StringUtils.cleanPath(
                    archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : "adjunto");
            String tipoArchivo = archivo.getContentType() != null
                    ? archivo.getContentType()
                    : "application/octet-stream";
            helper.addAttachment(nombreArchivo, new ByteArrayResource(archivo.getBytes()), tipoArchivo);

            // 4. JavaMailSender se conecta a smtp.gmail.com y envia el correo
            mailSender.send(mensaje);
        } catch (MessagingException | IOException e) {
            throw new MailPreparationException("No se pudo preparar el correo: " + e.getMessage(), e);
        }
    }
}
