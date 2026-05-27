package org.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.entity.EmailVerification;

public interface EmailVerificationService extends IService<EmailVerification> {
    
    /**
     * 发送验证码
     */
    boolean sendVerificationCode(String email);
    
    /**
     * 验证验证码
     */
    boolean verifyCode(String email, String code);
    
    /**
     * 验证并使用验证码（验证成功后标记为已使用）
     */
    boolean verifyAndUseCode(String email, String code);
}
