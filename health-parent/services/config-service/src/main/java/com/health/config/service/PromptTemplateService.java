package com.health.config.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Prompt模板引擎服务
 */
@Slf4j
@Service
public class PromptTemplateService {

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{(\\w+)\\}\\}");
    private static final Pattern CONDITIONAL_PATTERN = Pattern.compile("\\{\\?#(\\w+)\\}(.*?)\\{\\:/\\w+\\}", Pattern.DOTALL);
    private static final Pattern LOOP_PATTERN = Pattern.compile("\\{\\*(\\w+)\\}(.*?)\\{\\:/\\*\\w+\\}", Pattern.DOTALL);

    /**
     * 渲染Prompt模板
     */
    public String render(String template, Map<String, Object> variables) {
        if (template == null || template.isEmpty()) {
            return "";
        }

        String result = template;

        // 1. 处理条件语句 {?condition}content{:/condition}
        result = processConditionals(result, variables);

        // 2. 处理循环语句 {*list}content{/:*list}
        result = processLoops(result, variables);

        // 3. 处理简单变量 {{variable}}
        result = processVariables(result, variables);

        // 4. 处理内置函数
        result = processFunctions(result, variables);

        return result.trim();
    }

    /**
     * 处理变量替换
     */
    private String processVariables(String template, Map<String, Object> variables) {
        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String variableName = matcher.group(1);
            Object value = variables.get(variableName);
            String replacement = value != null ? escapeValue(value.toString()) : "";
            matcher.appendReplacement(result, replacement);
        }
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * 处理条件语句
     */
    private String processConditionals(String template, Map<String, Object> variables) {
        Matcher matcher = CONDITIONAL_PATTERN.matcher(template);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String condition = matcher.group(1);
            String content = matcher.group(2);

            boolean shouldInclude = evaluateCondition(condition, variables);
            String replacement = shouldInclude ? content : "";
            matcher.appendReplacement(result, replacement);
        }
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * 处理循环语句
     */
    private String processLoops(String template, Map<String, Object> variables) {
        Matcher matcher = LOOP_PATTERN.matcher(template);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String listName = matcher.group(1);
            String itemTemplate = matcher.group(2);

            Object listValue = variables.get(listName);
            StringBuilder loopResult = new StringBuilder();

            if (listValue instanceof List) {
                List<?> list = (List<?>) listValue;
                for (int i = 0; i < list.size(); i++) {
                    Object item = list.get(i);
                    Map<String, Object> itemVars = new HashMap<>(variables);
                    
                    if (item instanceof Map) {
                        itemVars.putAll((Map<?, ?>) item);
                    } else {
                        itemVars.put("item", item);
                    }
                    itemVars.put("index", i);
                    itemVars.put("first", i == 0);
                    itemVars.put("last", i == list.size() - 1);

                    String renderedItem = processVariables(itemTemplate, itemVars);
                    loopResult.append(renderedItem);
                }
            }

            matcher.appendReplacement(result, loopResult.toString());
        }
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * 处理内置函数
     */
    private String processFunctions(String template, Map<String, Object> variables) {
        String result = template;

        // 当前时间
        result = result.replace("{{currentTime}}", new Date().toString());
        
        // 当前日期
        result = result.replace("{{currentDate}}", 
            new java.text.SimpleDateFormat("yyyy-MM-dd").format(new Date()));

        // 当前时间戳
        result = result.replace("{{timestamp}}", String.valueOf(System.currentTimeMillis()));

        return result;
    }

    /**
     * 评估条件
     */
    private boolean evaluateCondition(String condition, Map<String, Object> variables) {
        Object value = variables.get(condition);
        
        if (value == null) {
            return false;
        }
        
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        
        if (value instanceof String) {
            return !((String) value).isEmpty();
        }
        
        if (value instanceof Collection) {
            return !((Collection<?>) value).isEmpty();
        }
        
        if (value instanceof Number) {
            return ((Number) value).doubleValue() != 0;
        }
        
        return true;
    }

    /**
     * 转义值
     */
    private String escapeValue(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }

    /**
     * 提取模板中的变量
     */
    public List<String> extractVariables(String template) {
        List<String> variables = new ArrayList<>();
        
        if (template == null) {
            return variables;
        }

        // 提取简单变量
        Matcher varMatcher = VARIABLE_PATTERN.matcher(template);
        while (varMatcher.find()) {
            String varName = varMatcher.group(1);
            if (!variables.contains(varName)) {
                variables.add(varName);
            }
        }

        // 提取条件变量
        Matcher condMatcher = CONDITIONAL_PATTERN.matcher(template);
        while (condMatcher.find()) {
            String condName = condMatcher.group(1);
            if (!variables.contains(condName)) {
                variables.add(condName);
            }
        }

        // 提取循环变量
        Matcher loopMatcher = LOOP_PATTERN.matcher(template);
        while (loopMatcher.find()) {
            String listName = loopMatcher.group(1);
            if (!variables.contains(listName)) {
                variables.add(listName);
            }
        }

        return variables;
    }

    /**
     * 验证模板语法
     */
    public List<String> validateTemplate(String template) {
        List<String> errors = new ArrayList<>();

        if (template == null || template.isEmpty()) {
            return errors;
        }

        // 检查未闭合的条件语句
        int conditionStart = countOccurrences(template, "{?");
        int conditionEnd = countOccurrences(template, "{:/");
        if (conditionStart != conditionEnd) {
            errors.add("条件语句不匹配：{?...} 和 {:...} 数量不一致");
        }

        // 检查未闭合的循环语句
        int loopStart = countOccurrences(template, "{*");
        int loopEnd = countOccurrences(template, "{/:*");
        if (loopStart != loopEnd) {
            errors.add("循环语句不匹配：{*...} 和 {/:*...} 数量不一致");
        }

        // 检查变量格式
        Matcher matcher = Pattern.compile("\\{\\{[^}]*[^\\w}][^}]*\\}\\}").matcher(template);
        while (matcher.find()) {
            errors.add("无效的变量格式: " + matcher.group());
        }

        return errors;
    }

    /**
     * 统计出现次数
     */
    private int countOccurrences(String text, String substring) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(substring, index)) != -1) {
            count++;
            index += substring.length();
        }
        return count;
    }

    /**
     * 生成变量示例数据
     */
    public Map<String, Object> generateSampleData(String template) {
        List<String> variables = extractVariables(template);
        Map<String, Object> sampleData = new HashMap<>();

        for (String var : variables) {
            // 根据变量名推断示例值
            if (var.contains("name") || var.contains("Name")) {
                sampleData.put(var, "张三");
            } else if (var.contains("age") || var.contains("Age")) {
                sampleData.put(var, 65);
            } else if (var.contains("gender") || var.contains("Gender")) {
                sampleData.put(var, "男");
            } else if (var.contains("phone") || var.contains("Phone")) {
                sampleData.put(var, "13800138000");
            } else if (var.contains("date") || var.contains("Date") || var.contains("time") || var.contains("Time")) {
                sampleData.put(var, new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            } else if (var.contains("list") || var.contains("List") || var.contains("items") || var.contains("Items")) {
                sampleData.put(var, Arrays.asList("项目1", "项目2", "项目3"));
            } else {
                sampleData.put(var, "示例值");
            }
        }

        return sampleData;
    }
}
