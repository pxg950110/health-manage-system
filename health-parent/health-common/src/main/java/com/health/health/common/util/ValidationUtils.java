package com.health.health.common.util;

import com.health.health.common.constants.Constants;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 数据验证工具类
 */
public class ValidationUtils {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{4,20}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d@$!%*?&]{8,}$"
    );
    private static final Pattern URL_PATTERN = Pattern.compile(
        "^(https?|ftp)://[^\\s/$.?#].[^\\s]*$"
    );
    private static final Pattern IP_V4_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$"
    );

    /**
     * 验证对象是否为null
     */
    public static boolean isNull(Object obj) {
        return obj == null;
    }

    /**
     * 验证对象是否不为null
     */
    public static boolean isNotNull(Object obj) {
        return obj != null;
    }

    /**
     * 验证字符串是否为空
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * 验证字符串是否不为空
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    /**
     * 验证集合是否为空
     */
    public static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }

    /**
     * 验证集合是否不为空
     */
    public static boolean isNotEmpty(Collection<?> collection) {
        return !isEmpty(collection);
    }

    /**
     * 验证数字是否在指定范围内
     */
    public static boolean isBetween(Number value, Number min, Number max) {
        if (value == null) {
            return false;
        }
        double doubleValue = value.doubleValue();
        return doubleValue >= min.doubleValue() && doubleValue <= max.doubleValue();
    }

    /**
     * 验证是否为有效的手机号
     */
    public static boolean isPhone(String phone) {
        return StringUtils.isNotEmpty(phone) && phone.length() == 11
            && phone.startsWith("1") && StringUtils.isPhone(phone);
    }

    /**
     * 验证是否为有效的邮箱
     */
    public static boolean isEmail(String email) {
        return StringUtils.isEmail(email);
    }

    /**
     * 验证是否为有效的用户名（4-20位字母数字下划线）
     */
    public static boolean isUsername(String username) {
        return StringUtils.isNotEmpty(username) && USERNAME_PATTERN.matcher(username).matches();
    }

    /**
     * 验证是否为强密码（至少8位，包含大小写字母和数字）
     */
    public static boolean isStrongPassword(String password) {
        return StringUtils.isNotEmpty(password) && PASSWORD_PATTERN.matcher(password).matches();
    }

    /**
     * 验证是否为中等强度密码（至少6位）
     */
    public static boolean isMediumPassword(String password) {
        return StringUtils.isNotEmpty(password) && password.length() >= 6;
    }

    /**
     * 验证是否为有效的URL
     */
    public static boolean isUrl(String url) {
        return StringUtils.isNotEmpty(url) && URL_PATTERN.matcher(url).matches();
    }

    /**
     * 验证是否为有效的IPv4地址
     */
    public static boolean isIpv4(String ip) {
        return StringUtils.isNotEmpty(ip) && IP_V4_PATTERN.matcher(ip).matches();
    }

    /**
     * 验证是否为数字
     */
    public static boolean isNumeric(String str) {
        if (StringUtils.isEmpty(str)) {
            return false;
        }
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 验证日期格式是否正确（yyyy-MM-dd）
     */
    public static boolean isValidDate(String date) {
        if (StringUtils.isEmpty(date)) {
            return false;
        }
        try {
            DateUtils.parseDate(date);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 验证年龄是否在合理范围内
     */
    public static boolean isValidAge(Integer age) {
        return age != null && isBetween(age, 0, 150);
    }

    /**
     * 验证身高是否在合理范围内（单位：cm）
     */
    public static boolean isValidHeight(Double height) {
        return height != null && isBetween(height, 30, 250);
    }

    /**
     * 验证体重是否在合理范围内（单位：kg）
     */
    public static boolean isValidWeight(Double weight) {
        return weight != null && isBetween(weight, 2, 300);
    }

    /**
     * 验证收缩压是否在合理范围内（单位：mmHg）
     */
    public static boolean isValidSystolicBP(Integer systolic) {
        return systolic != null && isBetween(systolic, 60, 250);
    }

    /**
     * 验证舒张压是否在合理范围内（单位：mmHg）
     */
    public static boolean isValidDiastolicBP(Integer diastolic) {
        return diastolic != null && isBetween(diastolic, 40, 150);
    }

    /**
     * 验证心率是否在合理范围内（单位：次/分）
     */
    public static boolean isValidHeartRate(Integer heartRate) {
        return heartRate != null && isBetween(heartRate, 30, 200);
    }

    /**
     * 验证血糖是否在合理范围内（单位：mmol/L）
     */
    public static boolean isValidBloodGlucose(Double glucose) {
        return glucose != null && isBetween(glucose, 1.0, 30.0);
    }

    /**
     * 验证体温是否在合理范围内（单位：℃）
     */
    public static boolean isValidTemperature(Double temperature) {
        return temperature != null && isBetween(temperature, 35.0, 42.0);
    }

    /**
     * 验证血氧饱和度是否在合理范围内（单位：%）
     */
    public static boolean isValidSpO2(Integer spO2) {
        return spO2 != null && isBetween(spO2, 70, 100);
    }

    /**
     * 验证BMI是否在合理范围内
     */
    public static boolean isValidBMI(Double bmi) {
        return bmi != null && isBetween(bmi, 10, 60);
    }

    /**
     * 计算并验证BMI
     */
    public static Double calculateBMI(Double height, Double weight) {
        if (!isValidHeight(height) || !isValidWeight(weight)) {
            return null;
        }
        double heightInMeters = height / 100;
        double bmi = weight / (heightInMeters * heightInMeters);
        return BigDecimal.valueOf(bmi).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
    }

    /**
     * 验证页码是否有效
     */
    public static boolean isValidPage(Integer page) {
        return page != null && page >= Constants.DEFAULT_PAGE;
    }

    /**
     * 验证页面大小是否有效
     */
    public static boolean isValidSize(Integer size) {
        return size != null && size > 0 && size <= Constants.MAX_SIZE;
    }

    private ValidationUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
