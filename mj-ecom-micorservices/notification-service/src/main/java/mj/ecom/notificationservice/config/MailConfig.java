package mj.ecom.notificationservice.config;

import lombok.RequiredArgsConstructor;
import mj.ecom.notificationservice.common.CommonEcomConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
@RequiredArgsConstructor
public class MailConfig extends CommonEcomConstants {

    @Value("${spring.mail.host}")
    private String host;

    @Value("${spring.mail.port}")
    private int port;

    @Value("${spring.mail.username}")
    private String username;

    @Value("${spring.mail.password}")
    private String password;

    @Value("${spring.mail.properties.mail.smtp.auth}")
    private boolean auth;

    @Value("${spring.mail.properties.mail.smtp.starttls.enable}")
    private boolean starttls;

    private static final int TIMEOUT = 20000;

    @Bean
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(host);
        mailSender.setPort(port);
        mailSender.setUsername(username);
        mailSender.setPassword(password);

        Properties props = mailSender.getJavaMailProperties();
        props.put(MAIL_SMTP_AUTH, auth);
        props.put(MAIL_SMTP_STARTTLS_ENABLE, starttls);
        props.put(MAIL_TRANSPORT_PROTOCOL, SMTP);
        props.put(MAIL_DEBUG, "true");

        // Additional properties for better HTML email support
        props.put(MAIL_SMTP_TIMEOUT, TIMEOUT);
        props.put(MAIL_SMTP_CONNECTION_TIMEOUT, TIMEOUT);
        props.put(MAIL_SMTP_WRITE_TIMEOUT, TIMEOUT);

        // For Gmail specifically
        if (host.contains(GMAIL)) {
            props.put(MAIL_SMTP_SSL_TRUST, SMTP_GMAIL_COM);
        }

        return mailSender;
    }
}