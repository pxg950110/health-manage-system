package com.health.auth.service;

import com.health.auth.entity.EmailVerificationCode;
import com.health.auth.repository.EmailVerificationCodeRepository;
import com.health.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * 邮箱验证码服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailVerificationService {
    private final EmailVerificationCodeRepository emailVerificationCodeRepository;

    private static final int CODE_EXPIRE_MINUTES = 10;
    private static final int CODE_LENGTH = 6;
    private static final String CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    /**
     * 生成6位随机验证码
     */
    private String generateCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return code.toString();
    }

    /**
     * 发送验证码到邮箱
     * 注意：这里使用简单的日志输出模拟，实际项目中应使用JavaMail或第三方服务
     */
    private void sendEmail(String email, String code) {
        log.info("发送验证码到邮箱: email={}, code={}", email, code);
        // TODO: 实际发送邮件功能
        // mailSender.send(new SimpleMailMessage());
    }

    /**
     * 发送验证码（公开方法，供Controller调用）
     */
    @Transactional
    public void sendVerificationCode(String email, String verificationType) {
        // 检查是否存在未过期的验证码
        Optional<EmailVerificationCode> existingCodeOpt = emailVerificationCodeRepository
                .findByEmailAndVerificationTypeAndIsUsedFalseOrderByCreatedAtDesc(email, verificationType);

        String code;
        if (existingCodeOpt.isPresent() && existingCodeOpt.get().getExpiresAt().isAfter(LocalDateTime.now())) {
            // 如果存在未过期的验证码，使用原验证码
            code = existingCodeOpt.get().getCode();
            log.info("使用现有未过期验证码: email={}, code={}", email, code);
        } else {
            // 生成新验证码
            code = generateCode();

            // 保存到数据库
            EmailVerificationCode verificationCodeEntity = new EmailVerificationCode();
            verificationCodeEntity.setEmail(email);
            verificationCodeEntity.setCode(code);
            verificationCodeEntity.setVerificationType(verificationType);
            verificationCodeEntity.setExpiresAt(LocalDateTime.now().plusMinutes(CODE_EXPIRE_MINUTES));
            verificationCodeEntity.setIsUsed(false);
            emailVerificationCodeRepository.save(verificationCodeEntity);
            log.info("生成新验证码: email={}, code={}", email, code);
        }

        // 发送邮件
        sendEmail(email, code);
    }

    /**
     * 验证验证码
     */
    @Transactional
    public boolean verifyCode(String email, String code, String verificationType) {
        // 查询数据库中的验证码记录
        Optional<EmailVerificationCode> verificationCodeRecordOpt = emailVerificationCodeRepository
                .findByEmailAndVerificationTypeAndIsUsedFalseOrderByCreatedAtDesc(email, verificationType);

        if (verificationCodeRecordOpt.isEmpty()) {
            throw new BusinessException("验证码不存在或已过期");
        }

        EmailVerificationCode verificationCodeRecord = verificationCodeRecordOpt.get();

        // 验证验证码是否正确
        if (!verificationCodeRecord.getCode().equals(code)) {
            throw new BusinessException("验证码错误");
        }

        // 检查是否已使用
        if (verificationCodeRecord.getIsUsed()) {
            throw new BusinessException("验证码已被使用");
        }

        // 检查是否过期
        LocalDateTime expiresAt = verificationCodeRecord.getExpiresAt();
        if (LocalDateTime.now().isAfter(expiresAt)) {
            throw new BusinessException("验证码已过期");
        }

        // 标记为已使用
        verificationCodeRecord.setIsUsed(true);
        emailVerificationCodeRepository.save(verificationCodeRecord);

        log.info("验证码验证成功: email={}", email);
        return true;
    }

    /**
     * 重新发送验证码
     */
    @Transactional
    public void resendCode(String email, String verificationType) {
        sendVerificationCode(email, verificationType);
        log.info("重新发送验证码: email={}", email);
    }

    /**
     * 检查是否可以发送验证码（频率限制检查）
     */
    public boolean canSendCode(String email) {
        Optional<EmailVerificationCode> existingCodeOpt = emailVerificationCodeRepository
                .findByEmailAndVerificationTypeAndIsUsedFalseOrderByCreatedAtDesc(email, "register");
        if (existingCodeOpt.isEmpty()) {
            return true;
        }
        EmailVerificationCode existingCode = existingCodeOpt.get();
        // 如果验证码已过期，可以发送新的
        if (existingCode.getExpiresAt().isBefore(LocalDateTime.now())) {
            return true;
        }
        // 如果验证码已使用，可以发送新的
        if (existingCode.getIsUsed()) {
            return true;
        }
        // 如果验证码创建时间超过1分钟，可以发送新的
        return existingCode.getCreatedAt().plusMinutes(1).isBefore(LocalDateTime.now());
    }
}
