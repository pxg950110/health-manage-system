package com.health.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.auth.dto.EmailVerificationStatusDTO;
import com.health.auth.dto.SendVerificationCodeRequest;
import com.health.auth.dto.VerifyEmailCodeRequest;
import com.health.auth.service.EmailVerificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 邮件控制器API测试
 * 测试邮箱验证码相关的接口功能
 */
@WebMvcTest(controllers = EmailController.class,
    excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class
    })
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false",
    "spring.cloud.openfeign.enabled=false"
})
@DisplayName("邮件控制器API测试")
class EmailControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmailVerificationService emailVerificationService;

    private SendVerificationCodeRequest sendVerificationCodeRequest;
    private VerifyEmailCodeRequest verifyEmailCodeRequest;

    @BeforeEach
    void setUp() {
        // 初始化发送验证码请求
        sendVerificationCodeRequest = new SendVerificationCodeRequest();
        sendVerificationCodeRequest.setEmail("test@example.com");
        sendVerificationCodeRequest.setVerificationType("register");

        // 初始化验证验证码请求
        verifyEmailCodeRequest = new VerifyEmailCodeRequest();
        verifyEmailCodeRequest.setEmail("test@example.com");
        verifyEmailCodeRequest.setCode("123456");
        verifyEmailCodeRequest.setVerificationType("register");
    }

    @Nested
    @DisplayName("发送验证码接口测试 - POST /email-verification/send")
    class SendVerificationCodeTests {

        @Test
        @DisplayName("发送验证码成功 - 注册类型")
        void testSendVerificationCode_Success_Register() throws Exception {
            // When & Then
            mockMvc.perform(post("/email-verification/send")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sendVerificationCodeRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("验证码发送成功"));

            // 验证服务方法被调用
            verify(emailVerificationService).sendVerificationCode("test@example.com", "register");
        }

        @Test
        @DisplayName("发送验证码成功 - 重置密码类型")
        void testSendVerificationCode_Success_ResetPassword() throws Exception {
            // Given
            sendVerificationCodeRequest.setVerificationType("reset_password");

            // When & Then
            mockMvc.perform(post("/email-verification/send")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sendVerificationCodeRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

            verify(emailVerificationService).sendVerificationCode("test@example.com", "reset_password");
        }

        @Test
        @DisplayName("发送验证码失败 - 邮箱地址为空")
        void testSendVerificationCode_Fail_EmailBlank() throws Exception {
            // Given
            sendVerificationCodeRequest.setEmail("");

            // When & Then
            mockMvc.perform(post("/email-verification/send")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sendVerificationCodeRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());

            // 验证服务方法未被调用
            verify(emailVerificationService, never()).sendVerificationCode(anyString(), anyString());
        }

        @Test
        @DisplayName("发送验证码失败 - 邮箱地址为null")
        void testSendVerificationCode_Fail_EmailNull() throws Exception {
            // Given
            sendVerificationCodeRequest.setEmail(null);

            // When & Then
            mockMvc.perform(post("/email-verification/send")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sendVerificationCodeRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("发送验证码失败 - 邮箱格式不正确")
        void testSendVerificationCode_Fail_InvalidEmailFormat() throws Exception {
            // Given
            sendVerificationCodeRequest.setEmail("invalid-email");

            // When & Then
            mockMvc.perform(post("/email-verification/send")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sendVerificationCodeRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("发送验证码失败 - 验证类型为空")
        void testSendVerificationCode_Fail_VerificationTypeBlank() throws Exception {
            // Given
            sendVerificationCodeRequest.setVerificationType("");

            // When & Then
            mockMvc.perform(post("/email-verification/send")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sendVerificationCodeRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("发送验证码失败 - 验证类型为null")
        void testSendVerificationCode_Fail_VerificationTypeNull() throws Exception {
            // Given
            sendVerificationCodeRequest.setVerificationType(null);

            // When & Then
            mockMvc.perform(post("/email-verification/send")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sendVerificationCodeRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("发送验证码失败 - 请求体为空")
        void testSendVerificationCode_Fail_EmptyBody() throws Exception {
            // When & Then
            mockMvc.perform(post("/email-verification/send")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}"))
                .andDo(print())
                .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("验证验证码接口测试 - POST /email-verification/verify")
    class VerifyEmailCodeTests {

        @Test
        @DisplayName("验证验证码成功")
        void testVerifyEmailCode_Success() throws Exception {
            // Given
            when(emailVerificationService.verifyCode(eq("test@example.com"), eq("123456"), eq("register")))
                .thenReturn(true);

            // When & Then
            mockMvc.perform(post("/email-verification/verify")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(verifyEmailCodeRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("验证码验证成功"));

            verify(emailVerificationService).verifyCode("test@example.com", "123456", "register");
        }

        @Test
        @DisplayName("验证验证码失败 - 邮箱地址为空")
        void testVerifyEmailCode_Fail_EmailBlank() throws Exception {
            // Given
            verifyEmailCodeRequest.setEmail("");

            // When & Then
            mockMvc.perform(post("/email-verification/verify")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(verifyEmailCodeRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());

            verify(emailVerificationService, never()).verifyCode(anyString(), anyString(), anyString());
        }

        @Test
        @DisplayName("验证验证码失败 - 邮箱格式不正确")
        void testVerifyEmailCode_Fail_InvalidEmailFormat() throws Exception {
            // Given
            verifyEmailCodeRequest.setEmail("invalid-email");

            // When & Then
            mockMvc.perform(post("/email-verification/verify")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(verifyEmailCodeRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("验证验证码失败 - 验证码为空")
        void testVerifyEmailCode_Fail_CodeBlank() throws Exception {
            // Given
            verifyEmailCodeRequest.setCode("");

            // When & Then
            mockMvc.perform(post("/email-verification/verify")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(verifyEmailCodeRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("验证验证码失败 - 验证码长度不足6位")
        void testVerifyEmailCode_Fail_CodeTooShort() throws Exception {
            // Given
            verifyEmailCodeRequest.setCode("123");

            // When & Then
            mockMvc.perform(post("/email-verification/verify")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(verifyEmailCodeRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("验证验证码失败 - 验证码长度超过6位")
        void testVerifyEmailCode_Fail_CodeTooLong() throws Exception {
            // Given
            verifyEmailCodeRequest.setCode("1234567");

            // When & Then
            mockMvc.perform(post("/email-verification/verify")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(verifyEmailCodeRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("验证验证码失败 - 验证类型为空")
        void testVerifyEmailCode_Fail_VerificationTypeBlank() throws Exception {
            // Given
            verifyEmailCodeRequest.setVerificationType("");

            // When & Then
            mockMvc.perform(post("/email-verification/verify")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(verifyEmailCodeRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("验证验证码失败 - 验证类型为null")
        void testVerifyEmailCode_Fail_VerificationTypeNull() throws Exception {
            // Given
            verifyEmailCodeRequest.setVerificationType(null);

            // When & Then
            mockMvc.perform(post("/email-verification/verify")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(verifyEmailCodeRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("重新发送验证码接口测试 - POST /email-verification/resend")
    class ResendCodeTests {

        @Test
        @DisplayName("重新发送验证码成功")
        void testResendCode_Success() throws Exception {
            // When & Then
            mockMvc.perform(post("/email-verification/resend")
                    .param("email", "test@example.com"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("验证码重新发送成功"));

            verify(emailVerificationService).resendCode("test@example.com", "register");
        }

        @Test
        @DisplayName("重新发送验证码 - 不同邮箱地址")
        void testResendCode_DifferentEmail() throws Exception {
            // When & Then
            mockMvc.perform(post("/email-verification/resend")
                    .param("email", "another@example.com"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

            verify(emailVerificationService).resendCode("another@example.com", "register");
        }

        @Test
        @DisplayName("重新发送验证码失败 - 邮箱参数缺失")
        void testResendCode_Fail_MissingEmailParam() throws Exception {
            // When & Then
            mockMvc.perform(post("/email-verification/resend"))
                .andDo(print())
                .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("获取验证状态接口测试 - GET /email-verification/status/{email}")
    class GetVerificationStatusTests {

        @Test
        @DisplayName("获取验证状态成功 - 可以发送")
        void testGetVerificationStatus_Success_CanSend() throws Exception {
            // Given
            when(emailVerificationService.canSendCode("test@example.com")).thenReturn(true);

            // When & Then
            mockMvc.perform(get("/email-verification/status/test@example.com"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.canSend").value(true))
                .andExpect(jsonPath("$.data.message").value("可以发送验证码"))
                .andExpect(jsonPath("$.data.nextAttemptTime").isEmpty());

            verify(emailVerificationService).canSendCode("test@example.com");
        }

        @Test
        @DisplayName("获取验证状态成功 - 不能发送")
        void testGetVerificationStatus_Success_CannotSend() throws Exception {
            // Given
            when(emailVerificationService.canSendCode("test@example.com")).thenReturn(false);

            // When & Then
            mockMvc.perform(get("/email-verification/status/test@example.com"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.canSend").value(false))
                .andExpect(jsonPath("$.data.message").value("请稍后再试"))
                .andExpect(jsonPath("$.data.nextAttemptTime").isNotEmpty());

            verify(emailVerificationService).canSendCode("test@example.com");
        }

        @Test
        @DisplayName("获取验证状态 - 不同邮箱地址")
        void testGetVerificationStatus_DifferentEmail() throws Exception {
            // Given
            when(emailVerificationService.canSendCode("another@example.com")).thenReturn(true);

            // When & Then
            mockMvc.perform(get("/email-verification/status/another@example.com"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.canSend").value(true));

            verify(emailVerificationService).canSendCode("another@example.com");
        }

        @Test
        @DisplayName("获取验证状态 - 邮箱包含特殊字符")
        void testGetVerificationStatus_EmailWithSpecialChars() throws Exception {
            // Given
            String emailWithDots = "user.name+tag@sub.example.com";
            when(emailVerificationService.canSendCode(emailWithDots)).thenReturn(true);

            // When & Then
            mockMvc.perform(get("/email-verification/status/" + emailWithDots))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

            verify(emailVerificationService).canSendCode(emailWithDots);
        }

        @Test
        @DisplayName("获取验证状态 - 返回包含时间戳")
        void testGetVerificationStatus_ContainsTimestamp() throws Exception {
            // Given
            when(emailVerificationService.canSendCode("test@example.com")).thenReturn(true);

            // When & Then
            mockMvc.perform(get("/email-verification/status/test@example.com"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.data.createdAt").exists());
        }
    }

    @Nested
    @DisplayName("综合场景测试")
    class IntegrationScenarioTests {

        @Test
        @DisplayName("完整流程 - 发送验证码后获取状态")
        void testCompleteFlow_SendThenCheckStatus() throws Exception {
            // Given
            when(emailVerificationService.canSendCode("test@example.com")).thenReturn(false);

            // When - 发送验证码
            mockMvc.perform(post("/email-verification/send")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sendVerificationCodeRequest)))
                .andExpect(status().isOk());

            // Then - 获取状态
            mockMvc.perform(get("/email-verification/status/test@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.canSend").value(false));
        }

        @Test
        @DisplayName("完整流程 - 发送并验证验证码")
        void testCompleteFlow_SendAndVerify() throws Exception {
            // Given
            when(emailVerificationService.verifyCode(eq("test@example.com"), eq("123456"), eq("register")))
                .thenReturn(true);

            // When - 发送验证码
            mockMvc.perform(post("/email-verification/send")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sendVerificationCodeRequest)))
                .andExpect(status().isOk());

            // Then - 验证验证码
            mockMvc.perform(post("/email-verification/verify")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(verifyEmailCodeRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("验证码验证成功"));
        }

        @Test
        @DisplayName("边界测试 - 验证码恰好6位")
        void testBoundary_CodeExactly6Digits() throws Exception {
            // Given
            verifyEmailCodeRequest.setCode("999999");
            when(emailVerificationService.verifyCode(eq("test@example.com"), eq("999999"), eq("register")))
                .thenReturn(true);

            // When & Then
            mockMvc.perform(post("/email-verification/verify")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(verifyEmailCodeRequest)))
                .andDo(print())
                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("边界测试 - 验证码含字母和数字")
        void testBoundary_CodeWithLettersAndNumbers() throws Exception {
            // Given
            verifyEmailCodeRequest.setCode("ABC123");
            when(emailVerificationService.verifyCode(eq("test@example.com"), eq("ABC123"), eq("register")))
                .thenReturn(true);

            // When & Then
            mockMvc.perform(post("/email-verification/verify")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(verifyEmailCodeRequest)))
                .andDo(print())
                .andExpect(status().isOk());
        }
    }
}
