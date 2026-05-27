package org.example.service;

public interface EmailService {
    
    /**
     * 发送注册验证码邮件
     */
    boolean sendVerificationEmail(String email, String code);
}
