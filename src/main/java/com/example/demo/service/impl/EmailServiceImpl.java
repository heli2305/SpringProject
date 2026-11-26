package com.example.demo.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.example.demo.service.EmailService;
import com.example.demo.util.OtpUtil;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${app.mail.from:}")
    private String mailFrom;

    @Value("${app.mail.dev-log-only:false}")
    private boolean devLogOnly;

    public EmailServiceImpl(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

    @Override
    public void sendOtpEmail(String toEmail, String fullName, String otp) {
        String displayName = (fullName == null || fullName.isBlank()) ? "bạn" : fullName.trim();

        if (devLogOnly) {
            log.info("[DEV-MAIL] OTP kích hoạt tài khoản cho {} ({}): {} (hiệu lực {} phút)",
                    displayName, toEmail, otp, OtpUtil.OTP_EXPIRY_MINUTES);
            return;
        }

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null
                || mailUsername == null || mailUsername.isBlank()
                || mailPassword == null || mailPassword.isBlank()) {
            throw new IllegalStateException(
                    "Chưa cấu hình SMTP email (spring.mail.username / spring.mail.password hoặc MAIL_USERNAME / MAIL_PASSWORD)");
        }

        String fromAddress = (mailFrom != null && !mailFrom.isBlank()) ? mailFrom.trim() : mailUsername.trim();
        String htmlBody = "<p>Xin chào <strong>" + escapeHtml(displayName) + "</strong>,</p>"
                + "<p>Mã OTP kích hoạt tài khoản của bạn là: "
                + "<strong style=\"font-size:20px; color:#009ee0;\">" + escapeHtml(otp) + "</strong></p>"
                + "<p>Mã có hiệu lực trong vòng <strong>" + OtpUtil.OTP_EXPIRY_MINUTES + " phút</strong>.</p>"
                + "<p>Nếu bạn không thực hiện yêu cầu này, vui lòng bỏ qua email.</p>";

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(toEmail);
            helper.setSubject("Mã OTP kích hoạt tài khoản - SpringProject");
            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (MessagingException | RuntimeException e) {
            throw new IllegalStateException("Gửi email OTP thất bại: " + e.getMessage(), e);
        }
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
