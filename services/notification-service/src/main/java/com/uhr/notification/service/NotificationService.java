package com.uhr.notification.service;

import com.uhr.notification.dto.SendNotificationRequest;
import com.uhr.notification.entity.Notification;
import com.uhr.notification.entity.NotificationTemplate;
import com.uhr.notification.repository.NotificationRepository;
import com.uhr.notification.repository.NotificationTemplateRepository;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepo;
    private final NotificationTemplateRepository templateRepo;
    private final JavaMailSender mailSender;
    private static final Pattern VAR_PATTERN = Pattern.compile("\\{\\{(\\w+)\\}\\}");

    @Transactional
    public Notification send(SendNotificationRequest request) {
        Notification notification = new Notification();
        notification.setRecipientType(request.recipientType() != null ? request.recipientType() : "USER");
        notification.setRecipientId(request.recipientId());
        notification.setRecipientEmail(request.recipientEmail());
        notification.setRecipientPhone(request.recipientPhone());
        notification.setChannel(request.channel().toUpperCase());
        notification.setTemplateKey(request.templateKey());
        notification.setStatus("PENDING");
        notification.setTemplateVariables(request.variables() != null ? request.variables().toString() : null);
        Notification saved = notificationRepo.save(notification);

        if ("EMAIL".equalsIgnoreCase(request.channel())) {
            sendEmail(saved, request);
        } else if ("SMS".equalsIgnoreCase(request.channel())) {
            sendSms(saved, request);
        } else if ("IN_APP".equalsIgnoreCase(request.channel())) {
            saved.setStatus("DELIVERED");
            saved.setSentAt(LocalDateTime.now());
            return notificationRepo.save(saved);
        }
        return saved;
    }

    private void sendEmail(Notification notification, SendNotificationRequest request) {
        if (request.recipientEmail() == null || request.recipientEmail().isBlank()) {
            markFailed(notification, "Recipient email is required");
            return;
        }
        try {
            String subject;
            String body;
            if (request.templateKey() != null) {
                Optional<NotificationTemplate> tpl = templateRepo.findByTemplateKey(request.templateKey());
                if (tpl.isEmpty()) {
                    markFailed(notification, "Template not found: " + request.templateKey());
                    return;
                }
                subject = replaceVariables(tpl.get().getSubject(), request.variables());
                body = replaceVariables(tpl.get().getBodyTemplate(), request.variables());
            } else {
                subject = "Notification from U Hr";
                body = "You have a new notification.";
            }
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(request.recipientEmail());
            helper.setSubject(subject);
            helper.setText(body, true);
            mailSender.send(message);
            notification.setSubject(subject);
            notification.setBody(body);
            notification.setStatus("SENT");
            notification.setSentAt(LocalDateTime.now());
            notificationRepo.save(notification);
            log.info("Email sent to {} - subject: {}", request.recipientEmail(), subject);
        } catch (Exception e) {
            log.error("Failed to send email to {}", request.recipientEmail(), e);
            markFailed(notification, e.getMessage());
        }
    }

    private void sendSms(Notification notification, SendNotificationRequest request) {
        if (request.recipientPhone() == null || request.recipientPhone().isBlank()) {
            markFailed(notification, "Recipient phone is required for SMS");
            return;
        }
        String body = "U Hr: You have a new notification. Please log in to the portal for details.";
        log.info("SMS would be sent to {} - body: {}", request.recipientPhone(), body);
        notification.setSubject("SMS");
        notification.setBody(body);
        notification.setStatus("SENT");
        notification.setSentAt(LocalDateTime.now());
        notificationRepo.save(notification);
    }

    private void markFailed(Notification notification, String error) {
        notification.setStatus("FAILED");
        notification.setErrorMessage(error);
        notification.setRetryCount(notification.getRetryCount() + 1);
        notificationRepo.save(notification);
    }

    private String replaceVariables(String template, Map<String, String> variables) {
        if (template == null || variables == null) return template;
        Matcher matcher = VAR_PATTERN.matcher(template);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = variables.getOrDefault(key, matcher.group(0));
            matcher.appendReplacement(sb, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    @Transactional
    public NotificationTemplate createTemplate(NotificationTemplate template) {
        return templateRepo.save(template);
    }

    public void seedDefaultTemplates() {
        if (templateRepo.findByTemplateKey("LEAVE_APPROVAL_REQUEST").isEmpty()) {
            NotificationTemplate t = new NotificationTemplate();
            t.setTemplateKey("LEAVE_APPROVAL_REQUEST");
            t.setName("Leave Approval Request");
            t.setChannel("EMAIL");
            t.setSubject("Leave Application from {{employeeName}}");
            t.setBodyTemplate("<p>Hi {{managerName}},</p><p>{{employeeName}} has applied for {{leaveType}} leave from {{fromDate}} to {{toDate}} ({{days}} days).</p><p>Reason: {{reason}}</p><p>Please log in to approve or reject.</p>");
            t.setDescription("Sent to manager when employee applies for leave");
            templateRepo.save(t);
        }
        if (templateRepo.findByTemplateKey("PAYSLIP_READY").isEmpty()) {
            NotificationTemplate t = new NotificationTemplate();
            t.setTemplateKey("PAYSLIP_READY");
            t.setName("Payslip Available");
            t.setChannel("EMAIL");
            t.setSubject("Payslip for {{month}} {{year}} is now available");
            t.setBodyTemplate("<p>Hi {{employeeName}},</p><p>Your payslip for {{month}} {{year}} is now available.</p><p>Net Pay: {{currency}} {{netPay}}</p><p>Log in to view and download your payslip.</p>");
            t.setDescription("Sent when monthly payslip is generated");
            templateRepo.save(t);
        }
        if (templateRepo.findByTemplateKey("BIRTHDAY_WISH").isEmpty()) {
            NotificationTemplate t = new NotificationTemplate();
            t.setTemplateKey("BIRTHDAY_WISH");
            t.setName("Birthday Wishes");
            t.setChannel("EMAIL");
            t.setSubject("Happy Birthday {{employeeName}}!");
            t.setBodyTemplate("<p>Hi {{employeeName}},</p><p>Wishing you a very happy birthday from the U Hr family! May this year bring you joy, success, and good health.</p><p>Cheers,<br>U Hr Team</p>");
            t.setDescription("Sent on employee's birthday");
            templateRepo.save(t);
        }
        if (templateRepo.findByTemplateKey("COMPLIANCE_DUE").isEmpty()) {
            NotificationTemplate t = new NotificationTemplate();
            t.setTemplateKey("COMPLIANCE_DUE");
            t.setName("Compliance Due Reminder");
            t.setChannel("EMAIL");
            t.setSubject("Compliance Due: {{eventName}}");
            t.setBodyTemplate("<p>Hi {{assignedTo}},</p><p>The following compliance event is due on {{dueDate}}:</p><p><strong>{{eventName}}</strong> ({{regulation}})</p><p>Severity: {{severity}}</p><p>Please ensure timely filing.</p>");
            t.setDescription("Sent when a compliance event is due soon");
            templateRepo.save(t);
        }
    }
}
