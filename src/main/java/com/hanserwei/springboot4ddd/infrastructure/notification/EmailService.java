package com.hanserwei.springboot4ddd.infrastructure.notification;

import com.hanserwei.springboot4ddd.application.port.EmailSender;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

/**
 * 邮件发送服务 —— {@link EmailSender} 的 JavaMailSender 实现
 *
 * <p>实现 {@link EmailSender} 端口，application 层通过接口注入，
 * 不直接依赖此类。
 *
 * @author Hanserwei
 * @since 1.0.0
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "notification.enabled", havingValue = "true")
public class EmailService implements EmailSender {

    private final JavaMailSender mailSender;
    private final String fromEmail;

    public EmailService(JavaMailSender mailSender,
                        @Value("${spring.mail.host}") String host,
                        @Value("${spring.mail.username}") String username,
                        @Value("${spring.mail.password}") String password) {
        Assert.hasText(host, "启用订单提醒时必须配置 spring.mail.host");
        Assert.hasText(username, "启用订单提醒时必须配置 spring.mail.username");
        Assert.hasText(password, "启用订单提醒时必须配置 spring.mail.password");
        this.mailSender = mailSender;
        this.fromEmail = username;
    }

    @Override
    public void sendSimpleEmail(String to, String subject, String content) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, false);

            mailSender.send(message);
            log.info("邮件发送成功 - 收件人: {}, 主题: {}", to, subject);
        } catch (MessagingException e) {
            log.error("邮件发送失败 - 收件人: {}, 主题: {}, 错误: {}", to, subject, e.getMessage(), e);
            throw new RuntimeException("邮件发送失败", e);
        }
    }

    @Override
    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("HTML邮件发送成功 - 收件人: {}, 主题: {}", to, subject);
        } catch (MessagingException e) {
            log.error("HTML邮件发送失败 - 收件人: {}, 主题: {}, 错误: {}", to, subject, e.getMessage(), e);
            throw new RuntimeException("HTML邮件发送失败", e);
        }
    }
}
