# EnvioCorreos7CM2

API REST con Spring Boot 4.1.1 que envía correos con archivo adjunto usando Gmail (SMTP),
`JavaMailSender` y `MimeMessageHelper`. Documentada con Springdoc OpenAPI (Swagger UI).

## Requisitos

- JDK 25 y Maven (incluido como `mvnw`)
- Una cuenta de Gmail con verificación en dos pasos activada
- Una **contraseña de aplicación** de Google (16 letras)

## Configuración

La cuenta no se escribe en el código. Se pasa con dos variables de entorno:

| Variable        | Valor                                   |
|-----------------|-----------------------------------------|
| `MAIL_USERNAME` | tu correo de Gmail                      |
| `MAIL_PASSWORD` | la contraseña de aplicación, sin espacios |

En IntelliJ: Run → Edit Configurations → EnvioCorreos7Cm2Application → Environment variables:
`MAIL_USERNAME=tucuenta@gmail.com;MAIL_PASSWORD=abcdefghijklmnop`

## Ejecutar

```bash
./mvnw spring-boot:run
```

- Swagger UI: http://localhost:8086/swagger-ui.html
- OpenAPI JSON: http://localhost:8086/v3/api-docs

## Endpoint

`POST /api/email/send` — `multipart/form-data`

| Campo          | Tipo   | Obligatorio | Descripción              |
|----------------|--------|-------------|--------------------------|
| `destinatario` | texto  | sí          | correo de quien recibe   |
| `asunto`       | texto  | sí          | máximo 200 caracteres    |
| `cuerpo`       | texto  | sí          | texto del mensaje        |
| `archivo`      | archivo| sí          | PDF, imagen, etc. ≤ 10 MB |

| Código | Significado |
|--------|-------------|
| 200 | Correo enviado |
| 400 | Falta un dato, correo inválido o archivo vacío |
| 413 | Archivo mayor a 10 MB |
| 500 | Gmail rechazó las credenciales o falló el envío |

Ejemplo con curl:

```bash
curl -X POST http://localhost:8086/api/email/send \
  -F "destinatario=destinatario@gmail.com" \
  -F "asunto=Prueba" \
  -F "cuerpo=Hola, te envío el reporte." \
  -F "archivo=@reporte.pdf"
```

## Estructura

```
src/main/java/com/ipn/mx/
├── EnvioCorreos7Cm2Application.java   arranque
├── config/OpenApiConfig.java          título y descripción de Swagger
├── controller/EmailController.java    endpoint POST /api/email/send
├── dto/RespuestaEmail.java            respuesta exitosa
├── dto/RespuestaError.java            respuesta de error
├── exception/ManejadorErrores.java    errores → JSON con código HTTP
└── service/
    ├── EmailService.java              interfaz
    └── impl/EmailServiceImpl.java     JavaMailSender + MimeMessageHelper
```
