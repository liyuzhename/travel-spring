package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 邮件服务：发送验证码邮件
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;

    public void sendVerificationCode(String to, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("【旅游社交】密码重置验证码");
        message.setText("您好，\n\n您正在重置密码，验证码为：" + code + "\n\n验证码有效期为 5 分钟，请勿泄露给他人。\n\n如非本人操作，请忽略此邮件。");
        mailSender.send(message);
        log.info("验证码邮件已发送至: {}", to);
    }
}
