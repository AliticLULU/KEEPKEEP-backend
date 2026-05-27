package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.entity.EmailVerification;
import org.example.mapper.EmailVerificationMapper;
import org.example.service.EmailVerificationService;
import org.example.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class EmailVerificationServiceImpl extends ServiceImpl<EmailVerificationMapper, EmailVerification> 
    implements EmailVerificationService {

    @Autowired
    private EmailService emailService;

    private static final int CODE_LENGTH = 6;
    private static final int EXPIRE_MINUTES = 5;

    @Override
    public boolean sendVerificationCode(String email) {
        String code = generateCode();
        
        EmailVerification verification = new EmailVerification();
        verification.setEmail(email);
        verification.setCode(code);
        verification.setExpireTime(LocalDateTime.now().plusMinutes(EXPIRE_MINUTES));
        verification.setStatus(0);
        verification.setCreatedAt(LocalDateTime.now());

        this.save(verification);

        boolean emailSent = emailService.sendVerificationEmail(email, code);
        
        if (emailSent) {
            System.out.println("=== 邮件发送成功 ===");
            System.out.println("收件人: " + email);
            System.out.println("验证码: " + code);
            System.out.println("有效期: " + EXPIRE_MINUTES + "分钟");
            System.out.println("==================");
        } else {
            System.out.println("=== 邮件发送失败 ===");
            System.out.println("收件人: " + email);
            System.out.println("==================");
        }

        return emailSent;
    }

    @Override
    public boolean verifyCode(String email, String code) {
        QueryWrapper<EmailVerification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("email", email)
                    .eq("code", code)
                    .eq("status", 0)
                    .gt("expire_time", LocalDateTime.now());
        
        return this.count(queryWrapper) > 0;
    }

    @Override
    public boolean verifyAndUseCode(String email, String code) {
        QueryWrapper<EmailVerification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("email", email)
                    .eq("code", code)
                    .eq("status", 0)
                    .gt("expire_time", LocalDateTime.now());

        EmailVerification verification = this.getOne(queryWrapper);
        
        if (verification != null) {
            verification.setStatus(1);
            this.updateById(verification);
            return true;
        }
        
        return false;
    }

    private String generateCode() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
