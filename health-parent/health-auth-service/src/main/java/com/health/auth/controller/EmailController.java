package com.health.auth.controller;

import com.health.auth.dto.EmailVerificationStatusDTO;
import com.health.auth.dto.VerifyEmailCodeRequest;
import com.health.auth.dto.SendVerificationCodeRequest;
import com.health.auth.service.EmailVerificationService;
import com.health.health.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 邮箱验证码控制器
 */
@Slf4j
@RestController
@RequestMapping("/email-verification")
@RequiredArgsConstructor
@Tag(name = "邮箱验证接口", description = "邮箱验证码相关接口")
public class EmailController {

    private final EmailVerificationService emailVerificationService;

    /**
     * 发送验证码
     */
    @PostMapping("/send")
    @Operation(summary = "发送验证码", description = "向用户邮箱发送6位数字验证码")
    public Result<Void> sendVerificationCode(@Valid @RequestBody SendVerificationCodeRequest request) {
        emailVerificationService.sendVerificationCode(request.getEmail(), request.getVerificationType());
        return Result.success("验证码发送成功", null);
    }

    /**
     * 验证验证码
     */
    @PostMapping("/verify")
    @Operation(summary = "验证验证码", description = "验证用户提交的验证码是否正确")
    public Result<Void> verifyEmailCode(@Valid @RequestBody VerifyEmailCodeRequest request) {
        emailVerificationService.verifyCode(request.getEmail(), request.getCode(), request.getVerificationType());
        return Result.success("验证码验证成功", null);
    }

    /**
     * 重新发送验证码
     */
    @PostMapping("/resend")
    @Operation(summary = "重新发送验证码", description = "重新发送验证码到用户邮箱")
    public Result<Void> resendCode(@Parameter(description = "邮箱地址") @RequestParam String email) {
        emailVerificationService.resendCode(email, "register");
        return Result.success("验证码重新发送成功", null);
    }

    /**
     * 获取邮箱验证状态
     */
    @GetMapping("/status/{email}")
    @Operation(summary = "获取验证状态", description = "查询指定邮箱的验证码发送状态")
    public Result<EmailVerificationStatusDTO> getVerificationStatus(@Parameter(description = "邮箱地址") @PathVariable String email) {
        // 检查是否在限制时间内
        Boolean canSend = emailVerificationService.canSendCode(email);

        return Result.success(EmailVerificationStatusDTO.builder()
                .canSend(canSend)
                .nextAttemptTime(canSend ? null : LocalDateTime.now().plusMinutes(1))
                .message(canSend ? "可以发送验证码" : "请稍后再试")
                .createdAt(LocalDateTime.now())
                .build());
    }
}
