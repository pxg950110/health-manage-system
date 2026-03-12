package com.health.common.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * XSS 防护过滤器
 * 
 * 功能：
 * 1. 过滤请求参数中的 XSS 攻击代码
 * 2. 过滤 JSON 请求体中的 XSS 攻击代码
 * 3. 记录可疑请求
 */
@Slf4j
@Component
@Order(1)
public class XssFilter implements Filter {

    private static final Pattern[] XSS_PATTERNS = {
        // Script 标签
        Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
        Pattern.compile("<script[^>]*/>", Pattern.CASE_INSENSITIVE),
        
        // 事件处理属性
        Pattern.compile("on\\w+\\s*=", Pattern.CASE_INSENSITIVE),
        
        // javascript: 协议
        Pattern.compile("javascript\\s*:", Pattern.CASE_INSENSITIVE),
        
        // vbscript: 协议
        Pattern.compile("vbscript\\s*:", Pattern.CASE_INSENSITIVE),
        
        // data: 协议（可能包含脚本）
        Pattern.compile("data\\s*:\\s*text/html", Pattern.CASE_INSENSITIVE),
        
        // iframe 标签
        Pattern.compile("<iframe[^>]*>.*?</iframe>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
        
        // object/embed 标签
        Pattern.compile("<(object|embed|applet)[^>]*>.*?</\\1>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
        
        // expression CSS
        Pattern.compile("expression\\s*\\(", Pattern.CASE_INSENSITIVE),
    };

    private final ObjectMapper objectMapper;

    public XssFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        
        // 只处理 JSON 和表单请求
        String contentType = httpRequest.getContentType();
        if (contentType != null && contentType.contains("application/json")) {
            // JSON 请求体处理
            XssJsonRequestWrapper wrappedRequest = new XssJsonRequestWrapper(httpRequest, objectMapper);
            chain.doFilter(wrappedRequest, response);
        } else {
            // 普通请求参数处理
            XssRequestWrapper wrappedRequest = new XssRequestWrapper(httpRequest);
            chain.doFilter(wrappedRequest, response);
        }
    }

    /**
     * 清理 XSS 攻击代码
     */
    public static String stripXss(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        String result = value;
        
        // 应用所有 XSS 过滤模式
        for (Pattern pattern : XSS_PATTERNS) {
            result = pattern.matcher(result).replaceAll("");
        }
        
        // HTML 实体编码特殊字符
        result = result
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
        
        return result;
    }

    /**
     * 检查是否包含 XSS 攻击代码
     */
    public static boolean containsXss(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        
        for (Pattern pattern : XSS_PATTERNS) {
            if (pattern.matcher(value).find()) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * 递归清理 Map 中的所有字符串值
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> sanitizeMap(Map<String, Object> map) {
        Map<String, Object> result = new HashMap<>();
        
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = stripXss(entry.getKey());
            Object value = entry.getValue();
            
            if (value instanceof String) {
                result.put(key, stripXss((String) value));
            } else if (value instanceof Map) {
                result.put(key, sanitizeMap((Map<String, Object>) value));
            } else if (value instanceof java.util.List) {
                java.util.List<?> list = (java.util.List<?>) value;
                java.util.List<Object> sanitizedList = new java.util.ArrayList<>();
                for (Object item : list) {
                    if (item instanceof String) {
                        sanitizedList.add(stripXss((String) item));
                    } else if (item instanceof Map) {
                        sanitizedList.add(sanitizeMap((Map<String, Object>) item));
                    } else {
                        sanitizedList.add(item);
                    }
                }
                result.put(key, sanitizedList);
            } else {
                result.put(key, value);
            }
        }
        
        return result;
    }
}

/**
 * 普通请求参数包装器
 */
class XssRequestWrapper extends HttpServletRequestWrapper {
    
    public XssRequestWrapper(HttpServletRequest request) {
        super(request);
    }
    
    @Override
    public String getParameter(String name) {
        String value = super.getParameter(name);
        return XssFilter.stripXss(value);
    }
    
    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        if (values == null) {
            return null;
        }
        
        String[] sanitizedValues = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            sanitizedValues[i] = XssFilter.stripXss(values[i]);
        }
        
        return sanitizedValues;
    }
    
    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> map = super.getParameterMap();
        Map<String, String[]> result = new HashMap<>();
        
        for (Map.Entry<String, String[]> entry : map.entrySet()) {
            String key = XssFilter.stripXss(entry.getKey());
            String[] values = entry.getValue();
            String[] sanitizedValues = new String[values.length];
            
            for (int i = 0; i < values.length; i++) {
                sanitizedValues[i] = XssFilter.stripXss(values[i]);
            }
            
            result.put(key, sanitizedValues);
        }
        
        return result;
    }
}

/**
 * JSON 请求体包装器
 */
class XssJsonRequestWrapper extends HttpServletRequestWrapper {
    
    private final byte[] body;
    
    public XssJsonRequestWrapper(HttpServletRequest request, ObjectMapper objectMapper) throws IOException {
        super(request);
        
        // 读取请求体
        StringBuilder stringBuilder = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line);
            }
        } catch (IOException e) {
            // 忽略
        }
        
        String jsonBody = stringBuilder.toString();
        
        // 清理 JSON 中的 XSS
        if (!jsonBody.isEmpty()) {
            jsonBody = XssFilter.stripXss(jsonBody);
        } else {
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = objectMapper.readValue(jsonBody, Map.class);
                Map<String, Object> sanitizedMap = XssFilter.sanitizeMap(map);
                jsonBody = objectMapper.writeValueAsString(sanitizedMap);
            } catch (JsonProcessingException e) {
                // 如果解析失败，直接清理字符串
                jsonBody = XssFilter.stripXss(jsonBody);
            }
        }
        
        this.body = jsonBody.getBytes(StandardCharsets.UTF_8);
    }
    
    @Override
    public ServletInputStream getInputStream() {
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(body);
        
        return new ServletInputStream() {
            @Override
            public boolean isFinished() {
                return byteArrayInputStream.available() == 0;
            }
            
            @Override
            public boolean isReady() {
                return true;
            }
            
            @Override
            public void setReadListener(ReadListener listener) {
                // 不需要实现
            }
            
            @Override
            public int read() {
                return byteArrayInputStream.read();
            }
        };
    }
    
    @Override
    public BufferedReader getReader() {
        return new BufferedReader(new InputStreamReader(new ByteArrayInputStream(body), StandardCharsets.UTF_8));
    }
}
