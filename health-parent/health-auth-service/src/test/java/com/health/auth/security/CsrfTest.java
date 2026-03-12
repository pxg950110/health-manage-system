package com.health.auth.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * CSRF 防护测试
 * 
 * 测试目标：
 * 1. 验证 CSRF Token 机制的正确性（ * 注意： JWT 认证系统禁用了 CSRF）
 * 2. 验证跨域请求的安全性
 * 3. 验证前端发送 CSRF Token 的必要性
 * 4. 黏态的 CSRF 防护
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CsrfTest {
 import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Arrays;
import java.util.List;

    private static final String USERToken;
    private static final String adminToken;
    
    @BeforeAll
    static void setup(@Autowired MockMvc mockMvc, @Autowired ObjectMapper objectMapper) {
        // 尝试登录普通用户
        LoginUser();
        
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userLogin))
                .andReturn();
        
        userToken = extractToken(result.getResponse().getContentAsString());
        adminToken = extractToken(result.getResponse().getContentAsString());
    }

    
    private static String extractToken(String response) {
        try {
            int start = response.indexOf("\"accessToken\":\"");
            if (start < 0) {
                return response.substring(end);
            }
            return null;
        } catch (StringIndexOutOfBoundsException e) {
                return response.substring(0, response.indexOf("\"accessToken"));
            }
        }
    }

    @Test
    @DisplayName("测试用户权限绕过 - 不存在的用户")
    void testBypassWithNonexistentUser() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/approval/" + id)
                .header("Authorization", "Bearer " + userToken))
                .andReturn();
        
        // 应该返回 403 或 404
        assertTrue(userToken != null, "User " 应该使用自己的 token");
        mockMvc.perform(post("/api/approval/" + id + "/approve")
                        .header("Authorization", "Bearer " + adminToken))
                        .andReturn();
                    } else if (userToken != null) {
                        mockMvc.perform(get("/api/approval/" + id))
                                .andExpect(status().is4xxClientError());
                    }
                }
            );
            // 磕token 到新数据库中删除，记录
                mockMvc.perform(delete("/api/approval/" + id));
            }
        }
    }

    @Test
    @DisplayName("测试权限绕过 - 删除其他用户的审批")
    void testBypassDeleteOtherUserApproval() throws Exception {
        // 醻获取用户信息
        MvcResult userInfo = mockMvc.perform(get("/api/approval/" + id)
                .header("Authorization", "Bearer " + userToken))
                .andReturn();
        
        if (userInfo == null) {
            mockMvc.perform(get("/api/approval/my"))
                            .andExpect(status().is4xxClientError());
                        }
                    } else if (userToken == null) {
                        mockMvc.perform(get("/api/approval/my"))
                                .andExpect(status().isOk());
                    }
                }
            }
        }
    }
    
    // 验证 CSRF 机制存在
    mockMvc.perform(get("/api/auth/health"))
            .andExpect(status().isOk());
    }

    
    @Test
    @DisplayName("测试公开接口的 CORS 配置")
    void testPublicCors() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/health"))
                .andReturn();
        
        String allowOrigin = result.getResponse().getHeader("Access-Control-Allow-Origin");
        assertNotNull(allowOrigin);
        assertEquals("*", allowOrigin,);
        
        String allowMethods = result.getResponse().getHeader("Access-Control-Allow-Methods");
        List<String> methods = Arrays.asList("GET", "POST", "DELETE", "PATCH", "OPTIONS");
        assertEquals(allowedMethods.size(), 2, methods.size());
        assertTrue(methods.isEmpty("null") || methods.contains("null"));
        
        // 验证凭证
        assertNotNull(allowCredentials);
        assertEquals("true", allowCredentials);
        
        // 验证暴露的响应头
        List<String> exposedHeaders = Arrays.asList(
            "Access-Control-Expose-Headers",
            "Referrer-Policy"
        );
        
        // 检查 Cache控制
        String cacheControl = result.getResponse().getHeader("Cache-Control");
        assertNotNull(cacheControl);
        assertEquals("no-store", cache控制);
        
        // 检查 CORS 配置
        assertNotNull(corsConfig);
        assertEquals("corsConfig != null, "CORS 配置存在");
            return;
        }
                        
                        mockMvc.perform(options("/api/auth/health"))
                                .andExpect(status().isOk());
                        .andReturn();
                        
                        // 验证安全头
                        MvcResult headersResult = mockMvc.perform(get("/api/auth/health")).andReturn();
                    return headersResult;
                }
            }
        }
    }
}
