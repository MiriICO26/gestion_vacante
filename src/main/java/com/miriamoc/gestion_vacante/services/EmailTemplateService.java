package com.miriamoc.gestion_vacante.services;

import com.sendgrid.*;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.IOException;

@Service
public class EmailTemplateService {

    private final TemplateEngine templateEngine;
    private final SendGrid sendGrid;
    private final String fromEmail;

    public EmailTemplateService(
            TemplateEngine templateEngine,
            @Value("${sendgrid.api.key}") String apiKey,
            @Value("${sendgrid.from.email}") String fromEmail) {
        this.templateEngine = templateEngine;
        this.sendGrid = new SendGrid(apiKey);
        this.fromEmail = fromEmail;
    }

    public void enviarEmailHtml(String to, String subject, String templateName, Context context) {
        try {
            // Procesar template Thymeleaf
            String htmlContent = templateEngine.process(templateName, context);

            Email from = new Email(fromEmail);
            Email toEmail = new Email(to);
            Content content = new Content("text/html", htmlContent);
            Mail mail = new Mail(from, subject, toEmail, content);

            Request request = new Request();
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());

            Response response = sendGrid.api(request);
            System.out.println("✅ Email enviado a: " + to + " | Status: " + response.getStatusCode());

        } catch (IOException e) {
            System.err.println("❌ Error enviando email: " + e.getMessage());
            throw new RuntimeException("Error al enviar email", e);
        }
    }

    // MÉTODO PARA CONFIRMACIÓN DE ENTREVISTA
    public void enviarConfirmacionEntrevista(String emailAspirante, String nombreAspirante, String tituloVacante, String enlaceConfirmacion) {
        Context context = new Context();
        context.setVariable("nombreAspirante", nombreAspirante);
        context.setVariable("tituloVacante", tituloVacante);
        context.setVariable("enlaceConfirmacion", enlaceConfirmacion);

        String asunto = "Confirmación de Entrevista - " + tituloVacante;
        enviarEmailHtml(emailAspirante, asunto, "email/confirmacion-entrevista", context);
    }

    // Métodos obsoletos, se pueden dejar vacíos o eliminar
    public void enviarEmailEntrevista(String emailAspirante, String nombreAspirante, String tituloVacante, String enlaceConfirmacion) { }
    public void enviarEmailEntrevista(Object solicitud) { }
}
