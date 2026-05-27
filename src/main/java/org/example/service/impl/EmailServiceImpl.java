package org.example.service.impl;

import org.example.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${email.from}")
    private String fromEmail;

    @Value("${email.subject}")
    private String emailSubject;

    @Override
    public boolean sendVerificationEmail(String email, String code) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject(emailSubject);
            message.setText(buildEmailContent(code));

            mailSender.send(message);
            return true;
        } catch (MailException e) {
            System.err.println("发送邮件失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private String buildEmailContent(String code) {
        return String.format("""
            您好！
            
            欢迎注册 KEEPKEEP 健身社交平台！
            
            您的注册验证码是：%s
            
            验证码有效期为5分钟，请尽快完成注册。
            
            如果这不是您本人操作，请忽略此邮件。
            
            祝您健身愉快！
            
            KEEPKEEP 团队
            """, code);
    }
}
