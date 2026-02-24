package com.health.health.common.util;

import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.http.HttpServletRequest;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.regex.Pattern;

/**
 * IP地址工具类
 */
@Slf4j
public class IpUtils {

    private static final Pattern IP_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$"
    );
    private static final String UNKNOWN = "unknown";
    private static final String LOCALHOST_IP = "127.0.0.1";

    /**
     * 获取客户端真实IP地址
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        String ip = null;

        // 1. 检查X-Forwarded-For头
        ip = request.getHeader("X-Forwarded-For");
        if (isValidIp(ip)) {
            int index = ip.indexOf(',');
            if (index != -1) {
                ip = ip.substring(0, index);
            }
            return ip;
        }

        // 2. 检查X-Real-IP头
        ip = request.getHeader("X-Real-IP");
        if (isValidIp(ip)) {
            return ip;
        }

        // 3. 最后使用request.getRemoteAddr()
        ip = request.getRemoteAddr();
        return ip;
    }

    /**
     * 验证IP地址是否有效
     */
    public static boolean isValidIp(String ip) {
        if (ip == null || ip.isEmpty() || UNKNOWN.equalsIgnoreCase(ip)) {
            return false;
        }
        return isIpv4(ip);
    }

    /**
     * 判断是否为IPv4地址
     */
    public static boolean isIpv4(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        return IP_PATTERN.matcher(ip).matches();
    }

    /**
     * 判断是否为内网IP
     */
    public static boolean isInternalIp(String ip) {
        if (!isValidIp(ip)) {
            return false;
        }

        if (ip.equals(LOCALHOST_IP)) {
            return true;
        }

        return ip.startsWith("10.")
            || ip.startsWith("192.168.")
            || (ip.startsWith("172.") && isPrivate172(ip));
    }

    /**
     * 判断是否为172.16.0.0 ~ 172.31.255.255
     */
    private static boolean isPrivate172(String ip) {
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            return false;
        }
        try {
            int second = Integer.parseInt(parts[1]);
            return second >= 16 && second <= 31;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 隐藏IP地址最后一段
     * 例如: 192.168.1.100 -> 192.168.1.*
     */
    public static String maskIp(String ip) {
        if (!isIpv4(ip)) {
            return ip;
        }
        int lastDot = ip.lastIndexOf('.');
        if (lastDot != -1) {
            return ip.substring(0, lastDot + 1) + "*";
        }
        return ip;
    }

    private IpUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
