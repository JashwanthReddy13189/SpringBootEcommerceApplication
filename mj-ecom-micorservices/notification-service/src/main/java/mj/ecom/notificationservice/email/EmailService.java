package mj.ecom.notificationservice.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mj.ecom.notificationservice.dto.EmailDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username:noreply.jashwanthreddy@gmail.com}")
    private String sender;

    // Main method to send emails (supports both text and HTML)
    public void sendSimpleMail(EmailDetails details) {
        try {
            log.info("Sending mail to {} ", details.getRecipient());

            // Check if HTML content should be sent
            if (details.isHtml()) {
                sendHtmlMail(details);
            } else {
                sendPlainTextMail(details);
            }

            log.info("Mail Sent Successfully to {}", details.getRecipient());
        } catch (Exception e) {
            log.error("Error while sending email to {}: {}", details.getRecipient(), e.getMessage(), e);
            throw new MailSendException("Failed to send email", e);
        }
    }

    // Private method to send plain text email
    private void sendPlainTextMail(EmailDetails details) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(details.getRecipient());
        message.setText(details.getMsgBody());
        message.setSubject(details.getSubject());
        javaMailSender.send(message);
    }

    // Private method to send HTML email
    private void sendHtmlMail(EmailDetails details) throws MessagingException {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        helper.setFrom(sender);
        helper.setTo(details.getRecipient());
        helper.setSubject(details.getSubject());
        helper.setText(details.getMsgBody(), true); // true indicates HTML content

        javaMailSender.send(mimeMessage);
    }

}
